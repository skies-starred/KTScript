package foo.starred.ktscript.core.modifier

import foo.starred.ktscript.KTScriptInitializer
import foo.starred.ktscript.core.host.KTScriptHost
import foo.starred.ktscript.core.modifier.PackageModifier.source
import foo.starred.ktscript.core.module.context.impl.KTScriptModuleContext
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.Version
import net.fabricmc.loader.api.metadata.version.VersionPredicate
import net.minecraft.SharedConstants
import java.io.File
import kotlin.script.experimental.api.*
import kotlin.script.experimental.jvm.dependenciesFromCurrentContext
import kotlin.script.experimental.jvm.jvm
import kotlin.script.experimental.jvm.updateClasspath

object CompilationModifier {
    private val defaults = listOf(
        "foo.starred.ktscript.api.annotation.dependency.Dependencies",
        "foo.starred.ktscript.api.annotation.type.Module",
        "foo.starred.ktscript.api.annotation.type.Library",
        "foo.starred.ktscript.api.event.core.*",
        "foo.starred.ktscript.api.event.impl.*",
        "foo.starred.ktscript.api.hook.data.hook.*",
        "foo.starred.ktscript.api.hook.context.*",
        "foo.starred.ktscript.api.network.*"
    )

    val configuration = ScriptCompilationConfiguration {
        compilerOptions("-jvm-target", "25", "-Xskip-prerelease-check", "-Xuse-fir-lt", "-Xbackend-threads=0", "-Xverify-ir=none", "-no-stdlib", "-no-reflect", "-nowarn")
        defaultImports(defaults)
        implicitReceivers(KotlinType(KTScriptModuleContext::class))

        refineConfiguration {
            beforeCompiling { context ->
                val file = context.script.locationId?.let { File(it) } ?: return@beforeCompiling context.compilationConfiguration.asSuccess()
                if (file.name != "main.kts" && file.name != "library.kts") return@beforeCompiling context.compilationConfiguration.asSuccess()

                val top = PackageModifier.top(file) ?: return@beforeCompiling context.compilationConfiguration.asSuccess()
                val sources = top.walkTopDown().filter { it.isFile && it.extension == "kts" && it != file && !it.name.startsWith(".") }.map { source(it) }.toList()
                val requested = libraries(context.script.text)
                val libraries = KTScriptInitializer.DIRECTORY.walkTopDown().filter { it.isDirectory && !it.name.startsWith(".") && it != top }.mapNotNull { it.resolve("library.kts").takeIf(File::isFile) }.filter { PackageModifier.module(it) in requested }.toList()
                val jars = libraries.mapNotNull { PackageModifier.key(it).let { (key, time) -> KTScriptHost.cache.resolve("$key-$time.jar").takeIf(File::isFile) } }

                ScriptCompilationConfiguration(context.compilationConfiguration) {
                    if (sources.isNotEmpty()) importScripts(sources)
                    if (jars.isNotEmpty()) updateClasspath(jars)
                    defaultImports(defaults)
                }.asSuccess()
            }
        }

        jvm {
            dependenciesFromCurrentContext(wholeClasspath = true)
        }
    }

    fun libraries(text: String): Set<String> {
        val match = Regex("""libraries\s*=\s*\[(.*?)]""", RegexOption.DOT_MATCHES_ALL).find(text) ?: return emptySet()
        val values = match.groupValues[1]
        return Regex(""""([^"]+)"""").findAll(values).map { it.groupValues[1] }.toSet()
    }

    fun validate(file: File, libraries: Array<String> = emptyArray(), mods: Array<String>, minecraft: Array<String>): Boolean {
        for (library in libraries) {
            val directory = KTScriptInitializer.DIRECTORY.resolve(library)
            if (directory.isDirectory && directory.resolve("library.kts").isFile) continue

            KTScriptInitializer.LOGGER.error("Failed to load ${file.name} because it is missing the library dependency '$library'")
            return false
        }

        for (predicate in mods) {
            val key = predicate.substringBefore(">=").substringBefore("<=").substringBefore(">").substringBefore("<").substringBefore("=").trim()
            val version = predicate.removePrefix(key).trim()

            val mod = FabricLoader.getInstance().getModContainer(key).orElse(null)
            if (mod == null) {
                KTScriptInitializer.LOGGER.error("Failed to load ${file.name} because it is missing the mod dependency '$key'")
                return false
            }

            if (version.isEmpty()) continue
            if (VersionPredicate.parse(version).test(mod.metadata.version)) continue

            KTScriptInitializer.LOGGER.error("Failed to load ${file.name} because its mod dependency '$key' is version ${mod.metadata.version.friendlyString} instead of '$version'")
            return false
        }

        val game = Version.parse(SharedConstants.getCurrentVersion().name())
        for (version in minecraft) {
            if (VersionPredicate.parse(version).test(game)) continue

            KTScriptInitializer.LOGGER.error("Failed to load ${file.name} because its Minecraft version is ${game.friendlyString} instead of '$version'")
            return false
        }

        return true
    }
}

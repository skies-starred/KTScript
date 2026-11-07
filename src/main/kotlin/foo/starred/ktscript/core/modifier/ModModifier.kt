package foo.starred.ktscript.core.modifier

import foo.starred.ktscript.KTScriptInitializer
import foo.starred.ktscript.api.annotation.dependency.Dependencies
import foo.starred.ktscript.api.annotation.type.Module
import foo.starred.ktscript.core.host.KTScriptHost
import foo.starred.ktscript.core.modifier.PackageModifier.key
import foo.starred.ktscript.core.modifier.PackageModifier.source
import foo.starred.ktscript.core.module.impl.KTScriptModule
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.jar.JarFile
import kotlin.script.experimental.api.*
import kotlin.script.experimental.jvm.baseClassLoader
import kotlin.script.experimental.jvm.jvm
import kotlin.script.experimental.jvm.updateClasspath

object ModModifier {
    val compiled = ConcurrentHashMap<String, CompiledScript>()

    fun compile(file: File): Boolean {
        val name = PackageModifier.module(file)
        val (key0, time0) = key(file)

        val jar = KTScriptHost.cache.resolve("$key0-$time0.jar")
        if (jar.isFile) {
            val script = KTScriptHost.jars.get(source(file), CompilationModifier.configuration)
            if (script != null) {
                compiled[name] = script
                return true
            }
        }

        try {
            val source = source(file)
            val requested = CompilationModifier.libraries(file.readText())
            val properties = requested.mapNotNull { it to (LibraryModifier.type(it) ?: return@mapNotNull null) }.toMap()

            val top = PackageModifier.top(file) ?: return false
            val libraries = KTScriptInitializer.DIRECTORY.walkTopDown().filter { it.isDirectory && !it.name.startsWith(".") && it != top }.mapNotNull { it.resolve("library.kts").takeIf(File::isFile) }.filter { PackageModifier.module(it) in requested }.toList()
            val jars = libraries.mapNotNull { key(it).let { (k0, t0) -> KTScriptHost.cache.resolve("$k0-$t0.jar").takeIf(File::isFile) } }

            val config = ScriptCompilationConfiguration(CompilationModifier.configuration) {
                if (jars.isNotEmpty()) updateClasspath(jars)
                if (properties.isNotEmpty()) providedProperties(properties)
            }

            val script = when (val result = KTScriptHost.host.runInCoroutineContext { KTScriptHost.host.compiler(source, config) }) {
                is ResultWithDiagnostics.Failure -> return KTScriptHost.error("compilation", file, result.reports)
                is ResultWithDiagnostics.Success -> result.value
            }

            compiled[name] = script
            return true
        } catch (exception: Throwable) {
            KTScriptInitializer.LOGGER.error("Script compilation error in ${file.name}", exception)
            return false
        }
    }

    fun eval(file: File): Boolean {
        val name = PackageModifier.module(file)
        val module = KTScriptInitializer.MODULES.computeIfAbsent(name) { KTScriptModule(name, file) }

        try {
            val script = compiled[name] ?: run {
                if (!compile(file)) return false
                compiled[name] ?: return false
            }

            val requested = CompilationModifier.libraries(file.readText())
            val instances = requested.mapNotNull { it to (LibraryModifier.libraries[it] ?: return@mapNotNull null) }.toMap()

            val evaluation = ScriptEvaluationConfiguration {
                jvm {
                    baseClassLoader(LibraryModifier.loader)
                }

                implicitReceivers(module)
                if (instances.isNotEmpty()) providedProperties(instances)
            }

            val klass = when (val result = KTScriptHost.host.runInCoroutineContext { script.getClass(evaluation) }) {
                is ResultWithDiagnostics.Failure -> return KTScriptHost.error("class load", file, result.reports)
                is ResultWithDiagnostics.Success -> result.value
            }

            val dependencies = klass.java.getAnnotation(Dependencies::class.java)
            if (dependencies != null && !CompilationModifier.validate(file, dependencies.libraries, dependencies.mods, dependencies.minecraft)) return false

            val reloadable = klass.java.getAnnotation(Module::class.java)?.reloadable != false
            module.reloadable = reloadable

            if (klass.java.getAnnotation(Module::class.java)?.autoInit != false) {
                autoInit(file, klass.java)
            }

            val eval = when (val result = KTScriptHost.host.runInCoroutineContext { KTScriptHost.host.evaluator(script, evaluation) }) {
                is ResultWithDiagnostics.Failure -> return KTScriptHost.error("evaluation", file, result.reports)
                is ResultWithDiagnostics.Success -> result.value
            }

            if (eval.returnValue is ResultValue.Error) {
                val error = (eval.returnValue as ResultValue.Error).error
                val root = generateSequence(error) { it.cause }.last()
                val trace = root.stackTrace.take(8).joinToString("\n   at ")

                KTScriptInitializer.LOGGER.error("Script evaluation error in ${file.name}:\n - ${root.javaClass.name}: ${root.message}\n   at $trace")
                return false
            }

            return true
        } catch (exception: Throwable) {
            KTScriptInitializer.LOGGER.error("Script evaluation error in ${file.name}", exception)
            return false
        }
    }

    private fun autoInit(file: File, classes: Class<*>) {
        val (key, time) = key(file)
        val jar = KTScriptHost.cache.resolve("$key-$time.jar")
        if (!jar.isFile) return

        JarFile(jar).use { zip ->
            for (entry in zip.entries().asSequence().filter { it.name.endsWith(".class") && !it.name.endsWith("_kts.class") }) {
                init(classes.classLoader, entry.name)
            }
        }
    }

    private fun init(loader: ClassLoader, name: String) {
        runCatching {
            loader.loadClass(name.removeSuffix(".class").replace('/', '.')).getDeclaredField("INSTANCE").get(null)
        }
    }
}

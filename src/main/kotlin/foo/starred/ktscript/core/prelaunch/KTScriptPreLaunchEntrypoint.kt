package foo.starred.ktscript.core.prelaunch

import foo.starred.kontext.api.network.builders.impl.DownloadBuilder
import foo.starred.ktscript.KTScriptInitializer
import foo.starred.ktscript.KTScriptInitializer.LOGGER
import foo.starred.ktscript.api.network.NetworkAPI
import kotlinx.coroutines.runBlocking
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint
import net.fabricmc.loader.impl.launch.FabricLauncherBase
import java.nio.file.Files
import java.nio.file.Path

object KTScriptPreLaunchEntrypoint : PreLaunchEntrypoint {
    private val directory: Path = FabricLoader.getInstance().configDir.resolve("KTScript/bundled")

    override fun onPreLaunch() {
        LOGGER.info("Loading Kotlin Scripting compiler dependencies...")
        Files.createDirectories(directory)

        FabricLauncherBase.getLauncher().addToClassPath(get("kotlin-compiler-embeddable"))
        LOGGER.info("Kotlin compiler dependencies added to classpath.")

        LOGGER.info("Pre-compiling KTScript modules...")
        KTScriptInitializer.compile()
        LOGGER.info("KTScript pre-compilation finished.")
    }

    @Suppress("SameParameterValue")
    private fun get(id: String): Path {
        val name = "$id-2.4.10.jar"
        val path = directory.resolve(name)
        if (Files.isRegularFile(path) && Files.size(path) > 0L) return path

        runBlocking {
            DownloadBuilder("https://repo1.maven.org/maven2/org/jetbrains/kotlin/$id/2.4.10/$name", path.toFile(), true, NetworkAPI).run()
        }

        return path
    }
}

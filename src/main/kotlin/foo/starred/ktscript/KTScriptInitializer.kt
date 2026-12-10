package foo.starred.ktscript

import foo.starred.kbus.impl.KBus
import foo.starred.kommand.IKommand
import foo.starred.kommand.scopes.KommandCommandScope
import foo.starred.kontext.api.storage.impl.generic.extension.boolean
import foo.starred.ktscript.core.annotation.loader.KTScriptAnnotationLoader
import foo.starred.ktscript.api.lifecycle.singleton.impl.KTScriptSingletons
import foo.starred.ktscript.core.host.KTScriptHost
import foo.starred.ktscript.core.modifier.LibraryModifier
import foo.starred.ktscript.core.modifier.ModModifier
import foo.starred.ktscript.core.modifier.PackageModifier
import foo.starred.ktscript.core.module.impl.KTScriptModule
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.util.Util
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.io.File
import java.util.concurrent.Callable
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.concurrent.thread
import foo.starred.ktscript.api.storage.JsonStore
import foo.starred.kontext.abstraction.client.extension.mainThread
import foo.starred.ktscript.api.messaging.enums.MessagePrefixType
import foo.starred.ktscript.api.messaging.impl.MessagingAPI.mod

//? if >= 26.3
//import com.mojang.blaze3d.Blaze3D

object KTScriptInitializer : ClientModInitializer, IKommand<FabricClientCommandSource> {
    private val lock = Any()

    override val loader: KommandCommandScope<FabricClientCommandSource> = KommandCommandScope()

    @JvmField
    val DIRECTORY = File(FabricLoader.getInstance().configDir.toFile(), "KTScript/scripts")

    @JvmField
    val LOGGER: Logger = LoggerFactory.getLogger(KTScriptInitializer::class.java)

    @JvmField
    val JSON: JsonStore = JsonStore("main/config")

    @JvmField
    val MODULES: ConcurrentHashMap<String, KTScriptModule> = ConcurrentHashMap()

    @JvmField
    val BUS: KBus = KBus()

    override fun onInitializeClient() {
        LOGGER.info("KTScript initialising...")

        KTScriptAnnotationLoader.load()
        compile()
        register()

        command("ktscript") {
            alias("kts")

            "reload" {
                task {
                    compile()
                    register(notify = true)
                }
            }

            "unload" {
                task {
                    unload()
                }
            }

            "files" {
                DIRECTORY.mkdirs()
                //? if >= 26.3 {
                /*Blaze3D.openPath(DIRECTORY.toPath())
                *///? } else {
                Util.getPlatform().openFile(DIRECTORY)
                //? }
            }
        }

        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            loader.register(dispatcher)
        }

        LOGGER.info("KTScript initialised.")
    }

    fun compile() {
        synchronized(lock) {
            PackageModifier.clear()
            DIRECTORY.mkdirs()

            val folders = DIRECTORY.walkTopDown().filter { it.isDirectory && !it.name.startsWith(".") }.toList()
            if (folders.isEmpty()) return

            val libraries = folders.mapNotNull { it.resolve("library.kts").takeIf(File::isFile) }
            val mods = folders.mapNotNull { it.resolve("main.kts").takeIf(File::isFile) }
            if (libraries.isEmpty() && mods.isEmpty()) return

            val jars = (libraries + mods).map { PackageModifier.key(it).let { (key, time) -> "$key-$time.jar" } }.toSet()
            KTScriptHost.cache.walkTopDown().filter { it.isFile && it.extension == "jar" && it.name !in jars }.forEach { it.delete() }

            for (library in libraries) {
                LibraryModifier.compile(library)
            }

            LibraryModifier.reload(libraries)

            val pool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors().coerceIn(2, 4))
            val futures = mods.map { pool.submit(Callable { ModModifier.compile(it) }) }

            pool.shutdown()
            for (future in futures) runCatching { future.get() }
        }
    }

    private fun register(notify: Boolean = false) {
        val folders = DIRECTORY.walkTopDown().filter { it.isDirectory && !it.name.startsWith(".") }.toList()

        val libraries = folders.mapNotNull { it.resolve("library.kts").takeIf(File::isFile) }
        val librariesSize = libraries.size
        val mods = folders.mapNotNull { it.resolve("main.kts").takeIf(File::isFile) }

        LibraryModifier.libraries.clear()
        val loadedLibrariesCount = libraries.count { LibraryModifier.load(it) }

        val current = mods.map { PackageModifier.module(it) }.toSet()
        val unloads = MODULES.values.filter { it.reloadable || it.name !in current }.map { it.name }.toSet()
        unregister(unloads)
        KTScriptSingletons.remove(unloads - current)

        val pendingMods = mods.filter { !MODULES.containsKey(PackageModifier.module(it)) }.sortedBy { it.name }
        val loadedModsCount = pendingMods.count { ModModifier.eval(it) }
        val modsSize = pendingMods.size

        val msg = "Loaded $loadedModsCount/$modsSize mods, $loadedLibrariesCount/$librariesSize libraries"
        if (!notify) return LOGGER.info("KTScript: $msg")

        val failed = loadedModsCount < modsSize || loadedLibrariesCount < librariesSize
        mainThread {
            if (failed) "$msg, check logs".mod(MessagePrefixType.ERROR)
            else msg.mod(MessagePrefixType.SUCCESS)
        }
    }

    private fun task(block: () -> Unit) {
        thread(name = "KTScript-Task", isDaemon = true) {
            synchronized(lock, block)
        }
    }

    private fun unload() {
        val count = MODULES.size
        unregister(MODULES.keys.toSet())
        LibraryModifier.reload(emptyList())
        ModModifier.compiled.clear()
        KTScriptSingletons.store.clear()
        mainThread { "Unloaded $count mods".mod(MessagePrefixType.SUCCESS) }
    }

    private fun unregister(modules: Set<String>) {
        for (name in modules) {
            MODULES.remove(name)?.unregister()
        }
    }

    object Data {
        const val id: String = /*$ mod_id*/"ktscript"

        var debug: Boolean by JSON.boolean("debug")
    }
}

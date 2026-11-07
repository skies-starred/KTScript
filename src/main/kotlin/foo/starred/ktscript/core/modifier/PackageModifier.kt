package foo.starred.ktscript.core.modifier

import foo.starred.ktscript.KTScriptInitializer
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.script.experimental.api.SourceCode
import kotlin.script.experimental.host.StringScriptSource
import kotlin.script.experimental.host.toScriptSource

object PackageModifier {
    private val cache = ConcurrentHashMap<File, Pair<String, Long>>()

    fun modify(file: File): String {
        val top = top(file) ?: file.parentFile ?: return "ktscript.scripts"
        val root = listOf(top.resolve("main.kts"), top.resolve("library.kts")).firstOrNull(File::isFile)
        val base = root?.useLines { a -> a.map { it.trim() }.firstOrNull { b -> b.startsWith("package ") }?.removePrefix("package ")?.trimEnd(';', ' ') } ?: "ktscript.scripts.${top.name}"

        val parent = if (file.isDirectory) file else file.parentFile ?: return base
        if (parent == top) return base

        val subpackage = parent.relativeTo(top).path.replace(File.separatorChar, '.').replace('/', '.')
        return "$base.$subpackage"
    }

    fun source(file: File): SourceCode {
        val text = file.readText()

        if (text.lineSequence().any { it.trim().startsWith("package ") }) {
            return file.toScriptSource()
        }

        return StringScriptSource(insert(file, text), file.name, file.absolutePath)
    }

    fun top(file: File): File? {
        val relative = file.relativeToOrNull(KTScriptInitializer.DIRECTORY)?.path ?: return null
        val first = relative.substringBefore(File.separatorChar).substringBefore('/')
        val directory = KTScriptInitializer.DIRECTORY.resolve(first)

        return if (directory.isDirectory && directory != KTScriptInitializer.DIRECTORY) directory else null
    }

    fun clear() {
        cache.clear()
    }

    fun module(file: File): String {
        return top(file)?.name ?: file.nameWithoutExtension
    }

    fun key(file: File): Pair<String, Long> {
        val existing = cache[file]
        if (existing != null) return existing

        val top = top(file) ?: return (file.nameWithoutExtension to file.lastModified()).also { cache[file] = it }
        var time = top.walkTopDown().filter { it.isFile && it.extension == "kts" }.maxOfOrNull { it.lastModified() } ?: file.lastModified()
        val main = top.resolve("main.kts")

        if (main.isFile) {
            val requested = CompilationModifier.libraries(main.readText())

            for (name in requested) {
                val directory = KTScriptInitializer.DIRECTORY.resolve(name)
                if (!directory.isDirectory) continue

                val stamp = directory.walkTopDown().filter { it.isFile && it.extension == "kts" }.maxOfOrNull { it.lastModified() } ?: 0L
                if (stamp <= time) continue

                time = stamp
            }
        }

        return (top.name to time).also { cache[file] = it }
    }

    private fun insert(file: File, text: String): String {
        var i0 = 0
        var i1 = 0
        var i2 = 0

        for (line in text.lineSequence()) {
            val line1 = line.trim()
            if (line1.isEmpty() || line1.startsWith("//") || line1.startsWith("/*") || line1.startsWith("*")) {
                i1 += line.length + 1
                continue
            }

            if (!line1.startsWith("@file:") && i0 == 0) {
                break
            }

            i0 += line.count { it == '(' } - line.count { it == ')' }
            if (i0 <= 0 && !line1.endsWith(",")) {
                i2 = i1 + line.length
                i0 = 0
            }

            i1 += line.length + 1
        }

        val pack = modify(file)
        if (i2 == 0 || i2 >= text.length) return "package $pack\n\n$text"

        return text.substring(0, i2) + "\n\npackage $pack\n\n" + text.substring(i2).trimStart()
    }
}

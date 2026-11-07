package foo.starred.ktscript.core.modifier

import org.objectweb.asm.*
import org.objectweb.asm.commons.ClassRemapper
import org.objectweb.asm.commons.Remapper
import org.objectweb.asm.tree.ClassNode
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.jar.JarEntry
import java.util.jar.JarFile
import java.util.jar.JarOutputStream

object CompilationBinaryModifier {
    fun promote(jar: File): Boolean {
        if (!jar.isFile) return false

        val classes = mutableMapOf<String, ByteArray>()
        val resources = mutableMapOf<String, ByteArray>()

        JarFile(jar).use { zip ->
            for (entry in zip.entries().asSequence()) {
                val bytes = zip.getInputStream(entry).readBytes()

                if (entry.name.endsWith(".class")) {
                    classes[entry.name] = bytes
                    continue
                }

                resources[entry.name] = bytes
            }
        }

        val scripts = resources.keys.filter { it.startsWith("META-INF/kotlin/script/") && it.endsWith(".kotlin_script") }.map { it.removePrefix("META-INF/kotlin/script/").removeSuffix(".kotlin_script").replace('.', '/') }.toSet()
        val nodes = classes.mapValues { (_, bytes) -> ClassNode().also { ClassReader(bytes).accept(it, ClassReader.SKIP_FRAMES) } }
        val renames = mutableMapOf<String, String>()

        for (node in nodes.values) {
            if (node.name !in scripts && node.methods.none { it.name == "main" && it.desc == "([Ljava/lang/String;)V" }) continue

            for (inner in node.innerClasses) {
                if (inner.outerName != node.name) continue
                val name0 = inner.innerName ?: continue
                val name1 = inner.name
                val prefix = name1.substringBeforeLast('/', "")

                renames[name1] = if (prefix.isEmpty()) name0 else "$prefix/$name0"
            }
        }

        if (renames.isEmpty()) return false

        for (klass in classes.keys) {
            val name = klass.removeSuffix(".class")
            for ((name0, name1) in renames.toMap()) {
                if (!name.startsWith("$name0$")) continue

                renames[name] = "$name1$" + name.removePrefix("$name0$")
            }
        }

        val remapper = ScriptRemapper(renames)
        val promoted = mutableMapOf<String, ByteArray>()

        for ((klass, bytes) in classes) {
            val name0 = klass.removeSuffix(".class")
            val name1 = renames[name0] ?: name0
            val reader = ClassReader(bytes)
            val writer = ClassWriter(ClassWriter.COMPUTE_MAXS)
            val visitor = ScriptClassRemapper(writer, remapper, renames)

            reader.accept(visitor, 0)
            promoted["$name1.class"] = writer.toByteArray()
        }

        val temporary = File(jar.parentFile, "${jar.name}.temporary")
        JarOutputStream(FileOutputStream(temporary)).use { stream ->
            for ((name, bytes) in resources) {
                stream.putNextEntry(JarEntry(name))
                stream.write(bytes)
                stream.closeEntry()
            }

            for ((name, bytes) in promoted) {
                stream.putNextEntry(JarEntry(name))
                stream.write(bytes)
                stream.closeEntry()
            }
        }

        runCatching {
            Files.move(temporary.toPath(), jar.toPath(), StandardCopyOption.REPLACE_EXISTING)
            return true
        }

        temporary.delete()
        return false
    }

    private class ScriptRemapper(private val renames: Map<String, String>) : Remapper(Opcodes.ASM9) {
        override fun map(internalName: String): String {
            return renames[internalName] ?: internalName
        }
    }

    private class ScriptClassRemapper(visitor: ClassVisitor, private val scriptRemapper: ScriptRemapper, private val renames: Map<String, String>) : ClassRemapper(Opcodes.ASM9, visitor, scriptRemapper) {
        override fun visitInnerClass(name: String, outerName: String?, innerName: String?, access: Int) {
            if (name in renames.keys) return
            if (name in renames.values && outerName != null && outerName in renames.keys) return

            super.visitInnerClass(name, outerName, innerName, access)
        }

        override fun visitOuterClass(owner: String, name: String?, descriptor: String?) {
            if (owner in renames.keys) return

            super.visitOuterClass(owner, name, descriptor)
        }

        override fun visitAnnotation(descriptor: String, visible: Boolean): AnnotationVisitor? {
            val delegate = super.visitAnnotation(descriptor, visible) ?: return null
            if (descriptor == "Lkotlin/Metadata;") return MetadataRemapper(api, delegate, scriptRemapper, renames)

            return delegate
        }
    }

    private class MetadataRemapper(api: Int, visitor: AnnotationVisitor, private val remapper: Remapper, private val renames: Map<String, String>) : AnnotationVisitor(api, visitor) {
        override fun visit(name: String?, value: Any?) {
            if (value !is String) {
                super.visit(name, value)
                return
            }

            var text: String = value
            for ((name0, name1) in renames) {
                if (!text.contains(name0)) continue

                text = text.replace(name0, name1)
            }

            super.visit(name, text)
        }

        override fun visitArray(name: String?): AnnotationVisitor {
            val delegate = super.visitArray(name)
            return MetadataRemapper(api, delegate, remapper, renames)
        }
    }
}

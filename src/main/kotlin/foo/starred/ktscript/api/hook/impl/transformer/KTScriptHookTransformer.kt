package foo.starred.ktscript.api.hook.impl.transformer

import foo.starred.ktscript.api.hook.context.KTScriptHookContext
import foo.starred.ktscript.api.hook.data.target.KTScriptHookTarget
import foo.starred.ktscript.api.hook.impl.dispatcher.KTScriptHookDispatcher
import foo.starred.ktscript.api.hook.impl.instance.KTScriptHookInstance
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Label
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type
import org.objectweb.asm.commons.AdviceAdapter
import org.objectweb.asm.commons.Method
import java.lang.instrument.ClassFileTransformer
import java.security.ProtectionDomain

class KTScriptHookTransformer : ClassFileTransformer {
    override fun transform(loader: ClassLoader?, className: String, classBeingRedefined: Class<*>?, protectionDomain: ProtectionDomain?, classfileBuffer: ByteArray): ByteArray? {
        val name = className.replace('/', '.')
        val targets = KTScriptHookInstance.targets.filter { it.klass == name }.takeIf { it.isNotEmpty() } ?: return null

        val reader = ClassReader(classfileBuffer)
        val writer = ClassWriter(reader, ClassWriter.COMPUTE_FRAMES or ClassWriter.COMPUTE_MAXS)

        reader.accept(visitor(writer, targets), ClassReader.EXPAND_FRAMES)
        return writer.toByteArray()
    }

    private fun visitor(writer: ClassWriter, targets: List<KTScriptHookTarget>): ClassVisitor {
        return object : ClassVisitor(Opcodes.ASM9, writer) {
            override fun visitMethod(access: Int, name: String, descriptor: String, signature: String?, exceptions: Array<out String>?): MethodVisitor {
                val visitor = super.visitMethod(access, name, descriptor, signature, exceptions)
                val target = targets.firstOrNull { it.matches(name, descriptor) } ?: return visitor

                return advice(visitor, access, name, descriptor, target)
            }
        }
    }

    private fun advice(visitor: MethodVisitor, access: Int, name: String, descriptor: String, target: KTScriptHookTarget): AdviceAdapter {
        val static = (access and Opcodes.ACC_STATIC) != 0
        val dispatcher = Type.getType(KTScriptHookDispatcher::class.java)
        val context = Type.getType(KTScriptHookContext::class.java)
        val objects = Type.getType(Array<Any?>::class.java)

        return object : AdviceAdapter(ASM9, visitor, access, name, descriptor) {
            override fun onMethodEnter() {
                val skip = Label()

                guard(skip)
                prepare()

                invokeStatic(dispatcher, Method("enter", "(ILjava/lang/String;Ljava/lang/Object;[Ljava/lang/Object;)Lfoo/starred/ktscript/api/hook/context/KTScriptHookContext;"))

                val args = Label()
                dup()
                ifNull(skip)

                dup()
                getField(context, "cancelled", BOOLEAN_TYPE)
                ifZCmp(EQ, args)

                when (returnType.sort) {
                    Type.VOID -> {
                        pop()
                        visitor.visitInsn(RETURN)
                    }

                    else -> {
                        getField(context, "value", Type.getType(Any::class.java))
                        val fallback = Label()

                        dup()
                        ifNull(fallback)
                        unbox(returnType)
                        returnValue()

                        mark(fallback)
                        pop()
                        default(returnType)
                        returnValue()
                    }
                }

                mark(args)
                for ((index, type) in argumentTypes.withIndex()) {
                    dup()
                    getField(context, "args", objects)
                    push(index)
                    arrayLoad(Type.getType(Any::class.java))

                    val nullable = Label()
                    val next = Label()

                    dup()
                    ifNull(nullable)
                    unbox(type)
                    storeArg(index)
                    goTo(next)

                    mark(nullable)
                    pop()
                    default(type)
                    storeArg(index)

                    mark(next)
                }

                pop()
                mark(skip)
            }

            override fun onMethodExit(opcode: Int) {
                if (opcode == ATHROW) return

                val skip = Label()
                guard(skip)

                val slot = if (returnType.sort == Type.VOID) -1 else newLocal(returnType).also { storeLocal(it) }

                prepare()

                when (returnType.sort) {
                    Type.VOID -> {
                        push(null as String?)
                    }

                    else -> {
                        loadLocal(slot)
                        box(returnType)
                    }
                }

                invokeStatic(dispatcher, Method("exit", "(ILjava/lang/String;Ljava/lang/Object;[Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))

                when (returnType.sort) {
                    Type.VOID -> {
                        pop()
                    }

                    else -> {
                        val fallback = Label()
                        val end = Label()

                        dup()
                        ifNull(fallback)
                        unbox(returnType)
                        goTo(end)

                        mark(fallback)
                        pop()
                        loadLocal(slot)

                        mark(end)
                    }
                }

                mark(skip)
            }

            private fun guard(label: Label) {
                getStatic(dispatcher, "ACTIVE", Type.getType(BooleanArray::class.java))
                push(target.id)
                arrayLoad(BOOLEAN_TYPE)
                ifZCmp(EQ, label)
            }

            private fun prepare() {
                push(target.id)
                push(name)

                when {
                    static -> push(null as String?)
                    else -> loadThis()
                }

                when {
                    argumentTypes.isEmpty() -> getStatic(dispatcher, "EMPTY_ARGS", objects)
                    else -> loadArgArray()
                }
            }

            private fun default(type: Type) {
                when (type.sort) {
                    Type.BOOLEAN, Type.BYTE, Type.CHAR, Type.SHORT, Type.INT -> {
                        push(0)
                    }

                    Type.LONG -> {
                        push(0L)
                    }

                    Type.FLOAT -> {
                        push(0f)
                    }

                    Type.DOUBLE -> {
                        push(0.0)
                    }

                    else -> {
                        push(null as String?)
                    }
                }
            }
        }
    }
}

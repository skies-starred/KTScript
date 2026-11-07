package foo.starred.ktscript.core.module.context.impl

import foo.starred.kbus.data.event.base.KBusEvent
import foo.starred.kbus.data.node.KBusNode
import foo.starred.kbus.extensions.on
import foo.starred.ktscript.KTScriptInitializer
import foo.starred.ktscript.api.event.impl.PacketEvent
import foo.starred.ktscript.api.hook.context.KTScriptHookContext
import foo.starred.ktscript.api.hook.data.hook.KTScriptHookAt
import foo.starred.ktscript.api.hook.data.registration.KTScriptHookRegistration
import foo.starred.ktscript.core.module.context.base.KTScriptModuleEventContext
import foo.starred.ktscript.core.module.context.base.KTScriptModuleHookContext
import foo.starred.ktscript.core.module.context.base.KTScriptModuleLifeCycleContext
import foo.starred.ktscript.core.module.context.base.KTScriptModuleStateContext
import net.minecraft.network.protocol.Packet
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList

abstract class KTScriptModuleContext(
    override val name: String,
    val file: File
) : KTScriptModuleEventContext, KTScriptModuleLifeCycleContext, KTScriptModuleStateContext, KTScriptModuleHookContext {
    override val nodes = CopyOnWriteArrayList<KBusNode<*>>()
    override val hooks = CopyOnWriteArrayList<KTScriptHookRegistration>()
    override val unloads = CopyOnWriteArrayList<() -> Unit>()

    inline fun <reified T : KBusEvent> on(priority: Int = 0, noinline handler: T.() -> Unit): KBusNode<T> {
        return KTScriptInitializer.BUS.on(priority, handler).also { node ->
            nodes.add(node)
        }
    }

    inline fun <reified E : PacketEvent, reified P : Packet<*>> on(priority: Int = 0, noinline handler: P.(E) -> Unit): KBusNode<*> {
        return on<E>(priority) {
            (packet as? P)?.handler(this)
        }
    }

    inline fun <reified T : Any> hook(method: String, at: KTScriptHookAt = HEAD, descriptor: String? = null, noinline handler: KTScriptHookContext<Any?>.(KTScriptHookContext<Any?>) -> Unit) {
        hook(T::class.java, method, at, descriptor, handler)
    }

    inline fun <reified T : Any> persist(noinline create: () -> T): T {
        return persist(T::class.java.name, create)
    }

    inline fun <reified T : Any> singleton(noinline create: () -> T): T {
        return persist(T::class.java.name, create)
    }
}

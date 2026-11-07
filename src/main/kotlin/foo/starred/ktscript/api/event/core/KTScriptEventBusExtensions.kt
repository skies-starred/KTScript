package foo.starred.ktscript.api.event.core

import foo.starred.kbus.data.event.base.KBusEvent
import foo.starred.kbus.data.node.KBusNode
import foo.starred.kbus.extensions.on
import foo.starred.ktscript.KTScriptInitializer
import foo.starred.ktscript.api.event.impl.PacketEvent
import net.minecraft.network.protocol.Packet

internal inline fun <reified T : KBusEvent> register(priority: Int = 0, noinline handler: T.() -> Unit): KBusNode<T> {
    return KTScriptInitializer.BUS.on(priority, handler)
}

internal inline fun <reified E : PacketEvent, reified P : Packet<*>> register(priority: Int = 0, noinline handler: P.(E) -> Unit): KBusNode<*> {
    return register<E>(priority) {
        (packet as? P)?.handler(this)
    }
}

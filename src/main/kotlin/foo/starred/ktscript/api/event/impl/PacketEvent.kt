package foo.starred.ktscript.api.event.impl

import foo.starred.kbus.data.event.traits.KBusCancellableTrait
import foo.starred.ktscript.api.event.core.KTScriptEvent
import net.minecraft.network.protocol.Packet

sealed class PacketEvent(open val packet: Packet<*>) : KTScriptEvent(), KBusCancellableTrait {
    data class Receive(
        override val packet: Packet<*>
    ) : PacketEvent(packet)

    data class Send(
        override val packet: Packet<*>
    ) : PacketEvent(packet)
}

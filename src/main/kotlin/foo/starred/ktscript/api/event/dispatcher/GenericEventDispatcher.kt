package foo.starred.ktscript.api.event.dispatcher

import foo.starred.kontext.abstraction.client.extension.mainThread
import foo.starred.ktscript.api.event.core.register
import foo.starred.ktscript.api.event.impl.MessageEvent
import foo.starred.ktscript.api.event.impl.PacketEvent
import foo.starred.ktscript.core.annotation.impl.LoadableKTScriptModule
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket

@LoadableKTScriptModule
object GenericEventDispatcher {
    init {
        register<PacketEvent.Receive, ClientboundSystemChatPacket> {
            mainThread {
                (if (this@register.overlay) MessageEvent.ActionBar(content) else MessageEvent.Chat.Receive(content)).post()
            }
        }

        register<PacketEvent.Receive, ClientboundSetTitleTextPacket> {
            if (MessageEvent.Title.Main(text).post()) it.cancel()
        }

        register<PacketEvent.Receive, ClientboundSetSubtitleTextPacket> {
            if (MessageEvent.Title.Sub(text).post()) it.cancel()
        }
    }
}

package foo.starred.ktscript.api.messaging.impl

import foo.starred.ktscript.KTScriptInitializer
import foo.starred.ktscript.api.messaging.enums.MessagePrefixType
import foo.starred.kontext.abstraction.chat.message.MinecraftMessages
import foo.starred.kontext.api.format.extension.component.literal
import foo.starred.kontext.api.text.parser.impl.parse
import net.minecraft.network.chat.Component

object MessagingAPI {
    @JvmStatic
    @JvmOverloads
    fun String.mod(prefixType: MessagePrefixType = MessagePrefixType.DEFAULT) {
        parse().mod(prefixType)
    }

    @JvmStatic
    @JvmOverloads
    fun Component.mod(prefixType: MessagePrefixType = MessagePrefixType.DEFAULT) {
        val colored = if (this.style.color == null) this.copy().withColor(0xFFFFFF) else this
        MinecraftMessages.display(prefixType.component.copy().append(" ".literal()).append(colored))
    }

    @JvmStatic
    fun String.debug() {
        if (KTScriptInitializer.Data.debug) mod(MessagePrefixType.DEBUG)
    }

    @JvmStatic
    fun Component.debug() {
        if (KTScriptInitializer.Data.debug) mod(MessagePrefixType.DEBUG)
    }
}

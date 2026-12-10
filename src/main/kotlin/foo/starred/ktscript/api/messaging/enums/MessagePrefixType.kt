package foo.starred.ktscript.api.messaging.enums

import foo.starred.kontext.api.text.parser.impl.parse
import net.minecraft.network.chat.Component

enum class MessagePrefixType(val component: Component) {
    DEFAULT("<#FFBCE2>[KTScript]".parse()),
    SUCCESS("<#55FF55>[KTScript]".parse()),
    ERROR("<#FF5555>[KTScript]".parse()),
    DEBUG("<#AA55FF>[KTScript]".parse())
}

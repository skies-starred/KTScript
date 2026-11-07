@file:Suppress("Unused")

package foo.starred.ktscript.api.event.impl

import foo.starred.kbus.data.event.traits.KBusCancellableTrait
import foo.starred.kontext.api.format.extension.string.stripped
import foo.starred.ktscript.api.event.core.KTScriptEvent
import net.minecraft.network.chat.Component

sealed class MessageEvent {
    sealed class Chat {
        data class Intercept(val message: Component) : KTScriptEvent(), KBusCancellableTrait {
            val stripped = message.stripped()
        }

        data class Receive(val message: Component) : KTScriptEvent() {
            val stripped = message.stripped()
        }
    }

    sealed class Title {
        data class Main(val message: Component) : KTScriptEvent(), KBusCancellableTrait

        data class Sub(val message: Component) : KTScriptEvent(), KBusCancellableTrait
    }

    data class ActionBar(val message: Component) : KTScriptEvent()
}

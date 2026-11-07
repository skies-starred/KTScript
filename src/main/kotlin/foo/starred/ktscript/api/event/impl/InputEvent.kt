package foo.starred.ktscript.api.event.impl

import foo.starred.kbus.data.event.traits.KBusCancellableTrait
import foo.starred.ktscript.api.event.core.KTScriptEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonInfo

sealed class InputEvent {
    sealed class Keyboard {
        data class Press(
            val keyEvent: KeyEvent
        ) : KTScriptEvent(), KBusCancellableTrait

        data class Release(
            val keyEvent: KeyEvent
        ) : KTScriptEvent()
    }

    sealed class Mouse {
        data class Press(
            val buttonInfo: MouseButtonInfo
        ) : KTScriptEvent(), KBusCancellableTrait

        data class Release(
            val buttonInfo: MouseButtonInfo
        ) : KTScriptEvent()

        data class Move(
            val x: Double,
            val y: Double
        ) : KTScriptEvent(), KBusCancellableTrait
    }
}

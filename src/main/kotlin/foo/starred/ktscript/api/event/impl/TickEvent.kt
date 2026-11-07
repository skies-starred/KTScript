package foo.starred.ktscript.api.event.impl

import foo.starred.ktscript.api.event.core.KTScriptEvent

sealed class TickEvent {
    sealed class Client {
        data object Start : KTScriptEvent()

        data object End : KTScriptEvent()
    }

    data object Server : KTScriptEvent()
}

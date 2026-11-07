package foo.starred.ktscript.api.event.core

import foo.starred.kbus.data.event.base.KBusEvent
import foo.starred.ktscript.KTScriptInitializer

abstract class KTScriptEvent : KBusEvent() {
    @Suppress("NOTHING_TO_INLINE")
    inline fun post(): Boolean {
        return post(KTScriptInitializer.BUS)
    }
}

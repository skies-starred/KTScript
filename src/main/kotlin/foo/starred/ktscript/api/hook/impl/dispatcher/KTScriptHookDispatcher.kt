@file:Suppress("UNUSED")

package foo.starred.ktscript.api.hook.impl.dispatcher

import foo.starred.ktscript.api.hook.context.KTScriptHookContext
import foo.starred.ktscript.api.hook.data.registration.KTScriptHookRegistration
import java.util.concurrent.CopyOnWriteArrayList

object KTScriptHookDispatcher {
    @JvmField
    val EMPTY_ARGS: Array<Any?> = emptyArray()

    @Volatile
    @JvmField
    var ACTIVE: BooleanArray = BooleanArray(64)

    @Volatile
    @JvmField
    var TABLE: Array<CopyOnWriteArrayList<KTScriptHookRegistration>?> = arrayOfNulls(64)

    @Synchronized
    fun ensure(id: Int) {
        if (id < ACTIVE.size) return

        val size = maxOf(ACTIVE.size * 2, id + 1)
        ACTIVE = ACTIVE.copyOf(size)
        TABLE = TABLE.copyOf(size)
    }

    @Synchronized
    fun enable(id: Int, list: CopyOnWriteArrayList<KTScriptHookRegistration>) {
        ensure(id)
        TABLE[id] = list

        val copy = ACTIVE.copyOf()
        copy[id] = true
        ACTIVE = copy
    }

    @Synchronized
    fun disable(id: Int) {
        if (id >= ACTIVE.size) return

        val copy = ACTIVE.copyOf()
        copy[id] = false
        ACTIVE = copy
    }

    @JvmStatic
    fun enter(id: Int, name: String, instance: Any?, args: Array<Any?>): KTScriptHookContext<Any?>? {
        val hooks = TABLE.getOrNull(id) ?: return null
        val context = KTScriptHookContext<Any?>(instance, name, args, at = HEAD)

        for (hook in hooks) {
            if (hook.at != HEAD && hook.at != REPLACE) continue
            hook.handler(context, context)
        }

        return context
    }

    @JvmStatic
    fun exit(id: Int, name: String, instance: Any?, args: Array<Any?>, return0: Any?): Any? {
        val hooks = TABLE.getOrNull(id) ?: return return0
        val context = KTScriptHookContext<Any?>(instance, name, args, return0, at = RETURN)

        for (hook in hooks) {
            if (hook.at != RETURN && hook.at != TAIL) continue
            hook.handler(context, context)
        }

        return context.value
    }
}

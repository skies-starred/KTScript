package foo.starred.ktscript.core.module.context.base

import java.util.concurrent.CopyOnWriteArrayList

interface KTScriptModuleLifeCycleContext {
    val unloads: CopyOnWriteArrayList<() -> Unit>

    fun unload(block: () -> Unit) {
        unloads.add(block)
    }

    fun <T : Any> T.autoClose(close: T.() -> Unit): T {
        unload {
            close(this)
        }

        return this
    }

    fun <T : AutoCloseable> T.autoClose(): T {
        unload {
            close()
        }

        return this
    }
}


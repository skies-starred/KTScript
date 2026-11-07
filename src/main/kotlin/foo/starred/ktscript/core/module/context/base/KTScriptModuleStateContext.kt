package foo.starred.ktscript.core.module.context.base

import foo.starred.ktscript.api.lifecycle.singleton.extension.bridge.data.KTScriptSingletonBridgeSlot
import foo.starred.ktscript.api.lifecycle.singleton.extension.state.data.KTScriptPersistedPropertyProvider
import foo.starred.ktscript.api.lifecycle.singleton.impl.KTScriptSingletons

interface KTScriptModuleStateContext {
    val name: String

    fun qualify(key: String): String {
        return if (key.startsWith("$name:")) key else "$name:$key"
    }

    fun <T : Any> state(default: T): KTScriptPersistedPropertyProvider<T> {
        return state("") { default }
    }

    fun <T : Any> state(key: String = "", default: () -> T): KTScriptPersistedPropertyProvider<T> {
        return KTScriptPersistedPropertyProvider(qualify(key), default)
    }

    fun <T : Any> persist(key: String, create: () -> T): T {
        return KTScriptSingletons.getOrCreate(qualify(key), create)
    }

    fun <T : Any> singleton(key: String, create: () -> T): T {
        return persist(key, create)
    }

    fun once(key: String, block: () -> Unit) {
        KTScriptSingletons.store.computeIfAbsent(qualify(key)) {
            block()
            true
        }
    }

    fun <T, R> bridge(key: String, fallback: R, action: (T) -> R): (T) -> R {
        val slot = persist(key) {
            KTScriptSingletonBridgeSlot(fallback, action)
        }

        slot.fallback = fallback
        slot.action = action

        return { slot.action(it) }
    }

    fun <T> bridge(key: String, action: (T) -> Unit): (T) -> Unit {
        return bridge(key, Unit, action)
    }

    fun <R> bridge(key: String, fallback: R, action: () -> R): () -> R {
        val invoker = bridge<Unit, R>(key, fallback) { action() }
        return { invoker(Unit) }
    }

    fun bridge(key: String, action: () -> Unit): () -> Unit {
        val invoker = bridge<Unit>(key) { action() }
        return { invoker(Unit) }
    }
}


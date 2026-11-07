package foo.starred.ktscript.api.lifecycle.singleton.extension.state.data

import foo.starred.ktscript.api.lifecycle.singleton.impl.KTScriptSingletons
import kotlin.reflect.KProperty

class KTScriptPersistedProperty<T : Any>(
    private val key: String,
    default: () -> T
) {
    @Suppress("UNCHECKED_CAST")
    var value: T = KTScriptSingletons.getOrCreate(key, default)

    operator fun getValue(thisRef: Any?, property: KProperty<*>): T {
        return value
    }

    operator fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
        this@KTScriptPersistedProperty.value = value
        KTScriptSingletons.store[key] = value
    }
}

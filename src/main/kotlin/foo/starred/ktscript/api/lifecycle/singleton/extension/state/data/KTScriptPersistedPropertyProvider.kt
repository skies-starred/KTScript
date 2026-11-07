package foo.starred.ktscript.api.lifecycle.singleton.extension.state.data

import kotlin.reflect.KProperty

class KTScriptPersistedPropertyProvider<T : Any>(
    private val key: String,
    private val default: () -> T
) {
    operator fun provideDelegate(thisRef: Any?, property: KProperty<*>): KTScriptPersistedProperty<T> {
        val target = key.ifEmpty { property.name }
        return KTScriptPersistedProperty(target, default)
    }
}

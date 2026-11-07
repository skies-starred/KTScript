package foo.starred.ktscript.api.lifecycle.singleton.extension.bridge.data

class KTScriptSingletonBridgeSlot<T, R>(
    var fallback: R,
    var action: (T) -> R
)

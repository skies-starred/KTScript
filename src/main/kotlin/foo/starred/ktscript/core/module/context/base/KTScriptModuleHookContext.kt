package foo.starred.ktscript.core.module.context.base

import foo.starred.ktscript.api.hook.context.KTScriptHookContext
import foo.starred.ktscript.api.hook.data.hook.KTScriptHookAt
import foo.starred.ktscript.api.hook.data.registration.KTScriptHookRegistration
import foo.starred.ktscript.api.hook.impl.instance.KTScriptHookInstance
import java.util.concurrent.CopyOnWriteArrayList

interface KTScriptModuleHookContext {
    val hooks: CopyOnWriteArrayList<KTScriptHookRegistration>

    fun hook(
        klass: Class<*>,
        method: String,
        at: KTScriptHookAt = HEAD,
        descriptor: String? = null,
        handler: KTScriptHookContext<Any?>.(KTScriptHookContext<Any?>) -> Unit
    ) {
        hooks += KTScriptHookInstance.register(klass, method, descriptor, at, handler)
    }

    fun hook(
        klass: String,
        method: String,
        at: KTScriptHookAt = HEAD,
        descriptor: String? = null,
        handler: KTScriptHookContext<Any?>.(KTScriptHookContext<Any?>) -> Unit
    ) {
        hook(Class.forName(klass), method, at, descriptor, handler)
    }
}

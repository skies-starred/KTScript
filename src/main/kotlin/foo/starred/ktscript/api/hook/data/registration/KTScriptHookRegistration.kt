package foo.starred.ktscript.api.hook.data.registration

import foo.starred.ktscript.api.hook.context.KTScriptHookContext
import foo.starred.ktscript.api.hook.data.hook.KTScriptHookAt

data class KTScriptHookRegistration(
    val at: KTScriptHookAt,
    val handler: KTScriptHookContext<Any?>.(KTScriptHookContext<Any?>) -> Unit
)

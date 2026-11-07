package foo.starred.ktscript.core.module.impl

import foo.starred.kontext.util.safely
import foo.starred.ktscript.api.hook.impl.instance.KTScriptHookInstance
import foo.starred.ktscript.api.lifecycle.singleton.impl.KTScriptSingletons
import foo.starred.ktscript.core.module.context.impl.KTScriptModuleContext
import java.io.File

class KTScriptModule(
    name: String,
    file: File,
    var reloadable: Boolean = true
) : KTScriptModuleContext(name, file) {
    fun unregister() {
        for (hook in unloads) safely { hook() }
        unloads.clear()

        for (node in nodes) node.unregister()
        nodes.clear()

        for (hook in hooks) KTScriptHookInstance.unregister(hook)
        hooks.clear()

        KTScriptSingletons.remove(setOf(name))
    }
}

package foo.starred.ktscript.core.module.context.base

import foo.starred.kbus.data.node.KBusNode
import java.util.concurrent.CopyOnWriteArrayList

interface KTScriptModuleEventContext {
    val nodes: CopyOnWriteArrayList<KBusNode<*>>
}

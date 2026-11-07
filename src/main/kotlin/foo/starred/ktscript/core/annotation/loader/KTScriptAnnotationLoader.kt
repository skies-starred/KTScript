package foo.starred.ktscript.core.annotation.loader

import foo.starred.klassgraph.KlassGraph
import foo.starred.kontext.util.safely
import foo.starred.ktscript.core.annotation.impl.LoadableKTScriptModule

object KTScriptAnnotationLoader {
    private val comparator = compareBy<Class<*>>({ it.getAnnotation(LoadableKTScriptModule::class.java)?.priority ?: 0 }, { it.name })

    fun load(pack: String = "foo.starred.ktscript") {
        KlassGraph.scan(KTScriptAnnotationLoader::class.java, pack).use { result ->
            val list = result.annotated<LoadableKTScriptModule>().sortedWith(comparator)

            for (klass in list) {
                safely {
                    Class.forName(klass.name)
                }
            }
        }
    }
}

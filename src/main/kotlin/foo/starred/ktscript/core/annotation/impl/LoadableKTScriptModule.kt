package foo.starred.ktscript.core.annotation.impl

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class LoadableKTScriptModule(val priority: Int = 0)

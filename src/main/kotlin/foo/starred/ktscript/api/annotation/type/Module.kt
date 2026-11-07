package foo.starred.ktscript.api.annotation.type

@Target(AnnotationTarget.FILE, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Module(
    val name: String = "",
    val description: String = "",
    val version: String = "1.0.0",
    val author: String = "",
    val autoInit: Boolean = true,
    val reloadable: Boolean = true
)

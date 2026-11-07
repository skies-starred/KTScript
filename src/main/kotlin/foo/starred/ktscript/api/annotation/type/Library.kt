package foo.starred.ktscript.api.annotation.type

@Target(AnnotationTarget.FILE, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Library(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val version: String = "1.0.0",
    val author: String = ""
)

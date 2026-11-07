package foo.starred.ktscript.api.annotation.dependency

@Target(AnnotationTarget.FILE, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Dependencies(
    val mods: Array<String> = [],
    val libraries: Array<String> = [],
    val minecraft: Array<String> = []
)

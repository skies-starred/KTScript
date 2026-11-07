package foo.starred.ktscript.api.network

import foo.starred.kontext.api.network.WebUtils
import foo.starred.kontext.api.network.builders.impl.DownloadBuilder
import foo.starred.kontext.api.network.builders.impl.RequestBuilder
import foo.starred.kontext.api.network.data.HttpRequest
import foo.starred.ktscript.KTScriptInitializer
import java.io.File

object NetworkAPI : WebUtils("ktscript", KTScriptInitializer.LOGGER)

fun String.request(type: HttpRequest = HttpRequest.GET, log: Boolean = true, block: RequestBuilder.() -> Unit = {}) {
    with(NetworkAPI) { request(type, log, block) }
}

fun String.download(output: File, log: Boolean = true, block: DownloadBuilder.() -> Unit = {}) {
    with(NetworkAPI) { download(output, log, block) }
}

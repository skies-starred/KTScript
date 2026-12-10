package foo.starred.ktscript.api.storage

import foo.starred.ktscript.KTScriptInitializer
import foo.starred.kontext.api.storage.impl.generic.impl.GenericJsonStore

class JsonStore(path: String, tts: Int = 15) : GenericJsonStore(KTScriptInitializer.Data.id, path, tts)

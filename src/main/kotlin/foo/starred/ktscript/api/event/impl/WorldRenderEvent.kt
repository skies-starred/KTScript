package foo.starred.ktscript.api.event.impl

import foo.starred.ktscript.api.event.core.KTScriptEvent
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext

sealed class WorldRenderEvent {
    data class Last(
        val context: LevelRenderContext
    ) : KTScriptEvent()
}

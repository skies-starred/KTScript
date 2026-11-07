package foo.starred.ktscript.api.event.impl

import foo.starred.ktscript.api.event.core.KTScriptEvent
import net.minecraft.world.entity.Entity

sealed class EntityEvent {
    data class Load(
        val entity: Entity
    ) : KTScriptEvent()

    data class Unload(
        val entity: Entity
    ) : KTScriptEvent()

    data class Death(
        val entity: Entity
    ) : KTScriptEvent()
}

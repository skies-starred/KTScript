package foo.starred.ktscript.api.event.impl

import foo.starred.ktscript.api.event.core.KTScriptEvent
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState

data class BlockEvent(
    val old: BlockState,
    val new: BlockState,
    val pos: BlockPos
) : KTScriptEvent()

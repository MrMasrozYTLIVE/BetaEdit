package dev.mitask.betaedit.data

import net.minecraft.util.math.Vec3i
import net.modificationstation.stationapi.api.block.BlockState

data class BlockInfo(
    val pos: Vec3i,
    val blockState: BlockState,
    val meta: Int
)

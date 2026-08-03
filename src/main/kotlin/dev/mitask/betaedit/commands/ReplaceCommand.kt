package dev.mitask.betaedit.commands

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import dev.mitask.betaedit.BetaEdit
import dev.mitask.betaedit.data.BlockInfo
import dev.mitask.betaedit.data.HistoryEdit
import dev.mitask.betaedit.util.Cuboid
import net.glasslauncher.glassbrigadier.api.argument.tileid.BlockId
import net.glasslauncher.glassbrigadier.api.argument.tileid.BlockIdArgumentType.getTileId
import net.glasslauncher.glassbrigadier.api.argument.tileid.BlockIdArgumentType.tileId
import net.glasslauncher.glassbrigadier.api.command.CommandProvider
import net.glasslauncher.glassbrigadier.api.command.GlassCommandSource
import net.glasslauncher.glassbrigadier.api.predicate.HasPermission.booleanPermission
import net.glasslauncher.glassbrigadier.impl.argument.GlassArgumentBuilder.argument
import net.glasslauncher.glassbrigadier.impl.argument.GlassArgumentBuilder.literal
import net.minecraft.util.math.Vec3i
import net.minecraft.world.LightType
import net.modificationstation.stationapi.api.registry.BlockRegistry
import kotlin.system.measureTimeMillis

class ReplaceCommand : CommandProvider {
    override fun get(): LiteralArgumentBuilder<GlassCommandSource> {
        return literal("/replace")
            .requires {
                if(it.player == null) {
                    it.sendFeedback("Only players can execute this command!")
                    return@requires false
                }

                return@requires booleanPermission("betaedit.replace").test(it)
            }.apply {
                then(argument("from", tileId()).apply {
                    then(argument("to", tileId()).apply {
                        executes { replace(it) }
                    })
                })
            }
    }

    fun replace(context: CommandContext<GlassCommandSource>): Int {
        val fromBlock: BlockId = getTileId(context, "from")
        val toBlock: BlockId = getTileId(context, "to")
        val user = BetaEdit.getUser(context.source.player?.name!!)

        val fromId = fromBlock.numericId
        val toId = toBlock.numericId

        val fromBlockName = if(fromId == 0) "Air" else BlockRegistry.INSTANCE.get(fromBlock.id)?.translatedName ?: "Unknown"
        val toBlockName = if(toId == 0) "Air" else BlockRegistry.INSTANCE.get(toBlock.id)?.translatedName ?: "Unknown"

        if(user.pos1 == null || user.pos2 == null) {
            context.source.sendFeedback("§cPos1 or Pos2 is not set!")
            return 1
        }

        val world = (context.getSource())?.world!!
        val cuboid = Cuboid(user.pos1!!, user.pos2!!)
        val history = HistoryEdit(world, cuboid, changedToId = toBlock.numericId)

        BetaEdit.tasks.add(cuboid)
        val time = measureTimeMillis {
            cuboid.forEach { x, y, z ->
                val blockState = world.getBlockState(x, y, z)
                val blockId = blockState.block.id

                if(blockId == fromId) {
                    history.blocks.add(BlockInfo(Vec3i(x, y, z), blockState, world.getBlockMeta(x, y, z)))
                    world.setBlock(x, y, z, toId, 0)
                }
            }
        }
        BetaEdit.tasks.remove(cuboid)
        user.addHistory(history)

        sendFeedbackAndLog(
            context.getSource(),
            "§aReplaced ${history.blocks.size} blocks from $fromBlockName to $toBlockName in ${if(time > 5000) "${time / 1000} seconds" else "$time ms"}"
        )

        val subCuboids = cuboid.getSubCuboids()
        sendFeedbackAndLog(
            context.getSource(),
            "§eQueueing ${subCuboids.size * 2} light updates"
        )
        for (sub in subCuboids) {
            world.queueLightUpdate(LightType.SKY, sub.minX, sub.minY, sub.minZ, sub.maxX, sub.maxY, sub.maxZ, false)
            world.queueLightUpdate(LightType.BLOCK, sub.minX, sub.minY, sub.minZ, sub.maxX, sub.maxY, sub.maxZ, false)
        }

        return 0
    }
}
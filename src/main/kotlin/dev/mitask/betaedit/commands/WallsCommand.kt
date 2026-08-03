package dev.mitask.betaedit.commands

import com.mojang.brigadier.arguments.IntegerArgumentType.getInteger
import com.mojang.brigadier.arguments.IntegerArgumentType.integer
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
import net.minecraft.world.World
import net.modificationstation.stationapi.api.registry.BlockRegistry
import kotlin.system.measureTimeMillis

class WallsCommand : CommandProvider {
    override fun get(): LiteralArgumentBuilder<GlassCommandSource> {
        return literal("/walls")
            .requires {
                if(it.player == null) {
                    it.sendFeedback("Only players can execute this command!")
                    return@requires false
                }

                return@requires booleanPermission("betaedit.walls").test(it)
            }
            .then(argument("id", tileId()).apply {
                executes { walls(it) }

                then(argument("meta", integer()).apply {
                    executes { wallsWithMeta(it) }
                })
            })
    }

    fun walls(context: CommandContext<GlassCommandSource>): Int {
        val block: BlockId = getTileId(context, "id")
        return walls(context, block)
    }

    fun wallsWithMeta(context: CommandContext<GlassCommandSource>): Int {
        val meta: Int = getInteger(context, "meta")
        val block: BlockId = getTileId(context, "id")
        return walls(context, block, meta)
    }

    fun walls(context: CommandContext<GlassCommandSource>, block: BlockId, meta: Int? = null): Int {
        val user = BetaEdit.getUser(context.source.player?.name!!)
        val blockName = if(block.numericId == 0) "Air" else BlockRegistry.INSTANCE.get(block.id)?.translatedName ?: "Unknown"

        if(user.pos1 == null || user.pos2 == null) {
            context.source.sendFeedback("§cPos1 or Pos2 is not set!")
            return 1
        }

        val world = (context.getSource())?.world!!
        val cuboid = Cuboid(user.pos1!!, user.pos2!!)
        val history = HistoryEdit(world, cuboid, changedToId = block.numericId, changedToMeta = meta)

        BetaEdit.tasks.add(cuboid)
        var affected = 0
        val time = measureTimeMillis {
            val minX: Int = cuboid.minX
            val minY: Int = cuboid.minY
            val minZ: Int = cuboid.minZ
            val maxX: Int = cuboid.maxX
            val maxY: Int = cuboid.maxY
            val maxZ: Int = cuboid.maxZ

            for (x in minX..maxX) {
                for (y in minY..maxY) {
                    if(setBlock(x, y, minZ, block, meta, world, history)) affected++
                    if(setBlock(x, y, maxZ, block, meta, world, history)) affected++
                }
            }

            for (y in minY..maxY) {
                for (z in minZ..maxZ) {
                    if(setBlock(minX, y, z, block, meta, world, history)) affected++
                        if(setBlock(maxX, y, z, block, meta, world, history)) affected++
                }
            }
        }
        BetaEdit.tasks.remove(cuboid)
        user.addHistory(history)

        sendFeedbackAndLog(
            context.getSource(),
            "§aSet $affected blocks to $blockName in ${if(time > 5000) "${time / 1000} seconds" else "$time ms"}"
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

    fun setBlock(x: Int, y: Int, z: Int, block: BlockId, meta: Int? = null, world: World, history: HistoryEdit): Boolean {
        val prevBlockState = world.getBlockState(x, y, z)
        val prevBlockMeta = world.getBlockMeta(x, y, z)

        if(world.setBlock(x, y, z, block.numericId, meta ?: 0)) {
            history.blocks.add(BlockInfo(Vec3i(x, y, z), prevBlockState, prevBlockMeta))
            return true
        }

        return false
    }
}
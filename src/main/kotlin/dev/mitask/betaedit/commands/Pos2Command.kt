package dev.mitask.betaedit.commands

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import dev.mitask.betaedit.BetaEdit
import net.glasslauncher.glassbrigadier.api.argument.coordinate.CoordinateArgumentType
import net.glasslauncher.glassbrigadier.api.argument.coordinate.CoordinateArgumentType.getCoordinate
import net.glasslauncher.glassbrigadier.api.command.CommandProvider
import net.glasslauncher.glassbrigadier.api.command.GlassCommandSource
import net.glasslauncher.glassbrigadier.api.predicate.HasPermission.booleanPermission
import net.glasslauncher.glassbrigadier.impl.argument.GlassArgumentBuilder
import net.glasslauncher.glassbrigadier.impl.argument.GlassArgumentBuilder.literal
import net.minecraft.util.math.Vec3i

class Pos2Command : CommandProvider {
    override fun get(): LiteralArgumentBuilder<GlassCommandSource> {
        return literal("/pos2")
            .requires {
                if(it.player == null) {
                    it.sendFeedback("Only players can execute this command!")
                    return@requires false
                }

                return@requires booleanPermission("betaedit.pos").test(it)
            }
            .executes { execute(it) }
            .then(GlassArgumentBuilder.argument("pos", CoordinateArgumentType.intCoordinate()).executes { execute(it) })
    }

    fun execute(context: CommandContext<GlassCommandSource>): Int {
        val player = context.source.player ?: return 1

        val user = BetaEdit.getUser(player.name)

        var pos: Vec3i? = null
        try {
            pos = getCoordinate(context, "pos").getVec3i(context.getSource())
        } catch (_: IllegalArgumentException) {}

        if(pos == null) user.pos2 = Vec3i(player.x.toInt(), player.y.toInt() - 2, player.z.toInt())
        else user.pos2 = pos

        context.source.sendFeedback("§bPos 2 set to [${user.pos2!!.x}, ${user.pos2!!.y}, ${user.pos2!!.z}]")

        return 0
    }
}
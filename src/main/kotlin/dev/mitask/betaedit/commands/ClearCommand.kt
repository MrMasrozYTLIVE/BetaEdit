package dev.mitask.betaedit.commands

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import dev.mitask.betaedit.BetaEdit
import net.glasslauncher.glassbrigadier.api.command.CommandProvider
import net.glasslauncher.glassbrigadier.api.command.GlassCommandSource
import net.glasslauncher.glassbrigadier.api.predicate.HasPermission.booleanPermission
import net.glasslauncher.glassbrigadier.impl.argument.GlassArgumentBuilder.literal

class ClearCommand : CommandProvider {
    override fun get(): LiteralArgumentBuilder<GlassCommandSource> {
        return literal("/clear")
            .requires {
                if(it.player == null) {
                    it.sendFeedback("Only players can execute this command!")
                    return@requires false
                }

                return@requires booleanPermission("betaedit.set").test(it)
            }
            .executes { context ->
                val source = context.source

                val user = BetaEdit.getUser(source.player!!.name)
                user.pos1 = null
                user.pos2 = null

                source.sendFeedback("§aRemoved selection")

                return@executes 0
            }
    }
}
package dev.mitask.betaedit.commands

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import dev.mitask.betaedit.BetaEdit
import net.glasslauncher.glassbrigadier.api.command.CommandProvider
import net.glasslauncher.glassbrigadier.api.command.GlassCommandSource
import net.glasslauncher.glassbrigadier.api.predicate.HasPermission.booleanPermission
import net.glasslauncher.glassbrigadier.impl.argument.GlassArgumentBuilder.argument
import net.glasslauncher.glassbrigadier.impl.argument.GlassArgumentBuilder.literal

class SchematicCommand : CommandProvider {
    override fun get(): LiteralArgumentBuilder<GlassCommandSource> {
        val root = literal("schematic")
            .requires {
                if(it.player == null) {
                    it.sendFeedback("Only players can execute this command!")
                    return@requires false
                }

                return@requires booleanPermission("betaedit.schematic").test(it)
            }

        val load = literal("load").apply {
            then(argument("schematic", StringArgumentType.string()).apply {
                executes {
                    BetaEdit.schematicStorage.load(it)
                    return@executes Command.SINGLE_SUCCESS
                }
                then(literal("--force").executes {
                    BetaEdit.schematicStorage.load(it, true)
                    return@executes Command.SINGLE_SUCCESS
                })
            })
        }.build()

        val list = literal("list").executes {
            BetaEdit.schematicStorage.list(it.source)

            return@executes Command.SINGLE_SUCCESS
        }.build()

        val save = literal("save").executes {
            it.source.sendFeedback("save")

            return@executes Command.SINGLE_SUCCESS
        }.build()

        val delete = literal("delete").executes {
            it.source.sendFeedback("delete")

            return@executes Command.SINGLE_SUCCESS
        }.build()

        return root.then(load).then(list).then(save).then(delete)
    }
}
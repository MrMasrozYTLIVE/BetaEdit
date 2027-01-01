package dev.mitask.betaedit.util

import com.mojang.brigadier.context.CommandContext
import net.fabricmc.api.EnvType
import net.fabricmc.loader.api.FabricLoader
import net.glasslauncher.glassbrigadier.api.command.GlassCommandSource
import net.minecraft.nbt.NbtIo
import net.minecraft.server.MinecraftServer
import java.io.File
import java.util.zip.GZIPOutputStream

// TODO: Write and read blocks
// Follow something similar to:
// https://minecraft.wiki/w/Schematic_file_format
// https://github.com/telvarost/CreativeEditorWands-StationAPI/blob/main/src/main/java/com/github/telvarost/creativeeditorwands/util/StructureStorage.java
class SchematicStorage {
    /**
     * Original class: https://github.com/telvarost/CreativeEditorWands-StationAPI/blob/main/src/main/java/com/github/telvarost/creativeeditorwands/util/StructureFolder.java
     * @author Telvarost
     */
    val schematicsDirectory: File =
        if (FabricLoader.getInstance().environmentType == EnvType.CLIENT) {
            FabricLoader.getInstance().gameDir.toFile().resolve("schematics")
        } else {
            val ms = (FabricLoader.getInstance().getGameInstance()) as MinecraftServer
            ms.getFile("schematics")
        }

    init {
        if(!schematicsDirectory.exists()) schematicsDirectory.mkdirs()
    }

    fun save() {
        val file = File("test")

        GZIPOutputStream(file.outputStream()).bufferedWriter().use {
            it.write("Test1")
            it.newLine()
            it.write("Test2")
            it.newLine()
            it.write("Test3")
            it.flush()
        }
    }

    fun load(context: CommandContext<GlassCommandSource>, force: Boolean = false) {
        var fileName = context.getArgument("schematic", String::class.java).replace("..", "")
        if(!fileName.endsWith(".schematic")) fileName = "$fileName.schematic"

        val file = schematicsDirectory.resolve(fileName)
        if(!file.exists()) {
            context.source.sendFeedback("Failed to load schematic: File $fileName does not exist")
            return
        }

        val nbt = NbtIo.readCompressed(file.inputStream())

        try {
            val schematic = Schematic.loadFromNBT(nbt, force)

            val player = context.source.player!!
            val world = player.world

            for (x in 0..<schematic.width) {
                for (y in 0..<schematic.height) {
                    for (z in 0..<schematic.length) {
                        val blockId = schematic.getBlock(x, y, z)
                        val meta = schematic.getData(x, y, z)

                        world.setBlock(player.x.toInt() + x, player.y.toInt() + y, player.z.toInt() + z, blockId, meta)
                    }
                }
            }
        } catch (e: Exception) {
            context.source.sendFeedback("Failed to load schematic: ${e.message}")
            e.printStackTrace()
        }
    }

    fun list(source: GlassCommandSource) {
        val schematics = schematicsDirectory.listFiles { it.exists() && it.isFile && it.extension.equals("schematic", true) }.mapNotNull { it.nameWithoutExtension }

        source.sendFeedback("Schematics:")
        schematics.forEach { source.sendFeedback(it) }
    }

    fun delete() {

    }
}
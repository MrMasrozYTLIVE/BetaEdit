package dev.mitask.betaedit.util

import net.minecraft.block.Block
import net.minecraft.nbt.NbtCompound

/**
 * https://minecraft.wiki/w/Schematic_file_format?oldid=372552
 *
 * [Short] Width: Size along the X axis.
 * [Short] Height: Size along the Y axis.
 * [Short] Length: Size along the Z axis.
 * [String] Materials: This will be "Classic" for schematics exported from Minecraft Classic levels, and "Alpha" for those from Minecraft Alpha, Minecraft Beta and Minecraft 1.0 levels.
 * [Byte Array] Blocks: Block IDs defining the terrain. 8 bits per block.
 * [Byte Array] Data: Block data additionally defining parts of the terrain. Only the lower 4 bits of each byte are used.
 * [NBT List / JSON Array] Entities: List of Compound tags.
 * [NBT List / JSON Array] TileEntities: List of Compound tags.
 */
class Schematic(
    val width: Int,
    val height: Int,
    val length: Int,
    val materials: SchematicMaterials,
    val blocks: IntArray,
    val data: IntArray,
) {
    private fun index(x: Int, y: Int, z: Int) = x + (y * length + z) * width

    fun getBlock(x: Int, y: Int, z: Int): Int = blocks[index(x, y, z)]
    fun getData(x: Int, y: Int, z: Int): Int = data[index(x, y, z)]

    companion object {
        fun loadFromNBT(nbt: NbtCompound, force: Boolean = false): Schematic {
            val width = nbt.getShort("Width").toInt()
            val height = nbt.getShort("Height").toInt()
            val length = nbt.getShort("Length").toInt()

            if(width <= 0 || height <= 0 || length <= 0) {
                throw IllegalArgumentException("File is not a schematic or is corrupted (Width, Height or Length is less or equals zero)")
            }

            val material = nbt.getString("Materials")
            val materials = SchematicMaterials.entries.find { it.name == material }
                ?: throw IllegalArgumentException("File is not a schematic or is corrupted (Uses unsupported materials: $material)")

            val unknownIds = mutableSetOf<Int>()
            val blocks = nbt.getByteArray("Blocks").let { bytes ->
                IntArray(bytes.size) { i ->
                    val id = bytes[i].toInt() and 0xFF
                    if (id in Block.BLOCKS.indices && Block.BLOCKS[id] != null) {
                        id
                    } else {
                        unknownIds.add(id)
                        0
                    }
                }
            }

            if (unknownIds.isNotEmpty() && !force) {
                throw IllegalArgumentException(
                    "Schematic contains unsupported block IDs: $unknownIds. Use --force to replace them with air."
                )
            }

            val data = nbt.getByteArray("Data").let { bytes ->
                IntArray(bytes.size) { bytes[it].toInt() and 0xFF }
            }

            return Schematic(width, height, length, materials, blocks, data)
        }
    }
}

enum class SchematicMaterials {
    Classic,  // Pre Alpha
    Alpha,    // Vanilla Alpha and higher
    Flattened // StationAPI Flattened
}
import org.gradle.language.jvm.tasks.ProcessResources
import java.io.File

// 1.20.1 reads tags, recipes and advancements from the plural folders
fun ProcessResources.legacyFolders() {
    eachFile {
        path = path
            .replace("/tags/block/", "/tags/blocks/")
            .replace("/tags/item/", "/tags/items/")
            .replace("/tags/entity_type/", "/tags/entity_types/")
            .replace("/recipe/", "/recipes/")
            .replace("/advancement/", "/advancements/")
            .replace("/loot_table/", "/loot_tables/")
    }
}

// before 1.21.2 armour layers are read from textures/models/armor; the art stays at the equipment paths.
// 1.20.1 masks go through the vanilla lookup (minecraft:dire_<name>), the reinforced overlay is drawn by Dire itself.
fun ProcessResources.legacyArmorTextures(resources: File, modId: String, legacy: Boolean) {
    val root = File(resources, "assets/$modId/textures/entity/equipment")
    for ((dir, layer) in listOf("humanoid" to 1, "humanoid_leggings" to 2)) {
        File(root, dir).listFiles { f -> f.extension == "png" }?.forEach { f ->
            val name = f.nameWithoutExtension
            val target = if (legacy && name != "reinforced") "assets/minecraft/textures/models/armor/${modId}_${name}_layer_$layer.png"
                else "assets/$modId/textures/models/armor/${name}_layer_$layer.png"
            from(f) {
                into(target.substringBeforeLast('/'))
                rename { target.substringAfterLast('/') }
            }
        }
    }
    exclude("assets/*/equipment/**", "assets/*/textures/entity/equipment/**")
}

// before 26.1 vanilla ignores light_emission and picks no translucent layer from the texture;
// NeoForge and Forge read both from their own model keys
fun ProcessResources.loaderModelData(dataKey: String) {
    filesMatching("assets/*/models/block/*.json") {
        filter { line ->
            val light = Regex("\"light_emission\": (\\d+),").find(line)
            when {
                line == "{" -> "{\n  \"render_type\": \"minecraft:translucent\","
                light != null -> "$line\n${line.substringBefore('"')}\"$dataKey\": { \"block_light\": ${light.groupValues[1]} },"
                else -> line
            }
        }
    }
}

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
    }
}

// before 1.21.2 the mask layer is read from textures/models/armor; the art stays at the equipment path
fun ProcessResources.legacyArmorTexture(texture: File, target: String) {
    from(texture) {
        into(target.substringBeforeLast('/'))
        rename { target.substringAfterLast('/') }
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

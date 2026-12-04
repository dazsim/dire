plugins {
    id("net.neoforged.moddev")
    id("neoforge-mutex")
}

// -Pversion=1.0.0-alpha.1 overrides mod.version for test jars
val modVersion = project.version.toString().takeIf { it != "unspecified" } ?: sc.properties.get<String>("mod.version")
val modId = sc.properties.get<String>("mod.id")
val modName = sc.properties.get<String>("mod.name")

version = modVersion
group = sc.properties.get<String>("mod.group")
base.archivesName = "$modId-neoforge-${sc.current.version}"

val requiredJava = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    else -> JavaVersion.VERSION_21
}

// json whose format changed between versions; 26.2 reads the 26.1 files, 26.3 reads 26.1 with its own files on top
val eras = when {
    sc.current.parsed >= "26.3" -> listOf("26.3", "26.1")
    sc.current.parsed >= "26.1" -> listOf("26.1")
    sc.current.parsed >= "1.21" -> listOf("1.21.1")
    else -> listOf("1.20.1")
}
val modern = sc.current.parsed >= "26.1"
sourceSets.main { eras.forEach { resources.srcDir(rootProject.file("src/eras/$it")) } }
fun packProp(key: String) = runCatching { sc.properties.get<String>(key) }.getOrDefault("")

neoForge {
    version = sc.properties.get<String>("deps.neo_loader")
    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
    runs {
        configureEach {
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }
        register("client") {
            gameDirectory = rootProject.file("runs/${sc.current.project}")
            client()
        }
        register("server") {
            gameDirectory = rootProject.file("runs/${sc.current.project}-server")
            server()
        }
    }
}

repositories {
    exclusiveContent {
        forRepository { maven { url = uri(Core.MAVEN) } }
        filter { includeGroup(Core.GROUP) }
    }
}

dependencies {
    if (!modern) compileOnly("org.jspecify:jspecify:1.0.0")
    jarJar(implementation(Core.artifact("neoforge", sc.current.version)) {
        version {
            strictly(Core.RANGE)
            prefer(Core.VERSION)
        }
    })
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava
    toolchain.languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
}

tasks {
    processResources {
        val props = mapOf(
            "id" to modId,
            "name" to modName,
            "version" to modVersion,
            "author" to sc.properties.get<String>("mod.author"),
            "license" to sc.properties.get<String>("mod.license"),
            "description" to sc.properties.get<String>("mod.description"),
            "minecraft" to sc.properties.get<String>("mod.mc_compat"),
            "neoforge" to sc.properties.get<String>("deps.neo_compat"),
            "fml" to sc.properties.get<String>("deps.neo_fml_compat"),
            "logo_key" to if (sc.current.parsed >= "26.2") "iconFile" else "logoFile",
            "pack_format" to packProp("mod.pack_format"),
            "pack_min" to packProp("mod.pack_min"),
            "pack_max" to packProp("mod.pack_max"),
        )
        inputs.properties(props)
        filesMatching(listOf("META-INF/neoforge.mods.toml", "pack.mcmeta")) { expand(props) }
        exclude("fabric.mod.json", "META-INF/mods.toml", "dire.forge.mixins.json")
        if (!modern) loaderModelData("neoforge_data")
        if (sc.current.parsed < "1.21.2") legacyArmorTextures(rootProject.file("src/main/resources"), modId, false)
    }

    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
    }

    withType<ProcessResources> {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }

    withType<Jar> {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        val name = sc.properties.get<String>("mod.name")
        inputs.property("mod_name", name)
        from(rootProject.file("LICENSE")) { rename { "${it}_$name" } }
    }

    jar {
        manifest.attributes(
            "Specification-Title" to modName,
            "Specification-Vendor" to sc.properties.get<String>("mod.author"),
            "Specification-Version" to modVersion,
            "Implementation-Title" to "neoforge",
            "Implementation-Version" to modVersion,
            "Implementation-Vendor" to sc.properties.get<String>("mod.author"),
            "Built-On-Minecraft" to sc.current.version,
        )
    }
}

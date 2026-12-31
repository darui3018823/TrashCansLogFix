plugins {
    id("net.fabricmc.fabric-loom")
    java
}

val minecraftVersion = property("minecraft_version") as String
val minecraftDependency = property("minecraft_dependency") as String
val loaderVersion = property("loader_version") as String
val buildNumber = property("build_number") as String

// {MinecraftMajor}.{MinecraftMinor}.{MinecraftPatch}.{BuildNum}, padding a missing patch with 0.
version = (minecraftVersion.split(".") + "0").take(3).joinToString(".") + ".$buildNumber"

repositories {
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") { name = "Modrinth" } }
        filter { includeGroup("maven.modrinth") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    implementation("net.fabricmc:fabric-loader:$loaderVersion")
    compileOnly("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
    // Modrinth version id of TacZ Refabricated 0.8.6+fabric26.3.
    compileOnly("maven.modrinth:tacz-refabricated-unofficial-port:${property("tacz_version")}")
    // Modrinth version id of Traveler's Backpack 11.4.8 for Fabric 26.3.
    compileOnly("maven.modrinth:travelersbackpack:${property("travelersbackpack_version")}")
    // Modrinth version id of Forge Config API Port 26.3.1, which holds the types of the backpack's config.
    compileOnly("maven.modrinth:ohNO6lps:${property("forge_config_api_port_version")}")
}

tasks.processResources {
    val values = mapOf(
        "version" to project.version.toString(),
        "minecraft_dependency" to minecraftDependency,
        "loader_version" to loaderVersion,
    )
    inputs.properties(values)
    filesMatching("fabric.mod.json") { expand(values) }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(25)
    options.encoding = "UTF-8"
}

tasks.jar {
    val projectName = project.name
    inputs.property("projectName", projectName)
    from("LICENSE") {
        rename { "${it}_$projectName" }
    }
}

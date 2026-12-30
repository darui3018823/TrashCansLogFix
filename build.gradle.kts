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

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    implementation("net.fabricmc:fabric-loader:$loaderVersion")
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

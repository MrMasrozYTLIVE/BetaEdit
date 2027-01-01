import java.net.URI

plugins {
    id("maven-publish")
    id("fabric-loom") version "1.17.20"
    id("babric-loom-extension") version "1.17.5"
    kotlin("jvm")
    kotlin("kapt") version "2.3.10"
    id("com.hypherionmc.modutils.modpublisher") version "2.1.8+snapshot.4"
    kotlin("plugin.lombok") version "2.3.10"
}

//noinspection GroovyUnusedAssignment

base.archivesName = project.properties["archives_base_name"] as String
version = project.properties["mod_version"] as String
group = project.properties["maven_group"] as String

loom {
//	accessWidenerPath = file("src/main/resources/examplemod.accesswidener")
}

repositories {
    maven("https://maven.glass-launcher.net/snapshots/")
    maven("https://maven.glass-launcher.net/releases/")
    maven("https://maven.glass-launcher.net/babric")
    maven("https://maven.minecraftforge.net/")
    maven("https://jitpack.io/")
    mavenCentral()
    mavenLocal()
    exclusiveContent {
        forRepository {
            maven("https://api.modrinth.com/maven")
        }
        filter {
            includeGroup("maven.modrinth")
        }
    }
}

val modApiInclude: Configuration by configurations.dependencyScope("modApiInclude")

configurations.modApi { extendsFrom(modApiInclude) }
configurations.include { extendsFrom(modApiInclude) }

dependencies {
    minecraft("com.mojang:minecraft:b1.7.3")
    mappings("net.glasslauncher:biny:${project.properties["yarn_mappings"]}:v2")
    modImplementation("net.fabricmc:fabric-loader:${project.properties["loader_version"]}")
    modApiInclude("net.fabricmc:fabric-language-kotlin:1.13.9+kotlin.2.3.10")

    implementation("org.apache.logging.log4j:log4j-core:2.17.2")

    implementation("org.slf4j:slf4j-api:1.8.0-beta4")
    implementation("org.apache.logging.log4j:log4j-slf4j18-impl:2.17.1")

    // convenience stuff
    // adds some useful annotations for data classes. does not add any dependencies
    compileOnly("org.projectlombok:lombok:1.18.42")
    annotationProcessor("org.projectlombok:lombok:1.18.42")

    // adds some useful annotations for miscellaneous uses. does not add any dependencies, though people without the lib will be missing some useful context hints.
    implementation("org.jetbrains:annotations:23.0.0")
    implementation("com.google.guava:guava:33.2.1-jre")

    // StAPI itself.
    // transitiveImplementation tells babric loom that you want this dependency to be pulled into other mod's development workspaces. Best used ONLY for required dependencies.
    modImplementation("net.modificationstation:StationAPI:${project.properties["stationapi_version"]}")

    // Extra mods.
    // https://github.com/calmilamsy/glass-config-api
    modImplementation("net.glasslauncher.mods:GlassConfigAPI:${project.properties["gcapi_version"]}")
    // https://github.com/calmilamsy/modmenu
    modImplementation("net.glasslauncher.mods:ModMenu:${project.properties["modmenu_version"]}")
    // https://github.com/Glass-Series/Always-More-Items
    modImplementation("net.glasslauncher.mods:AlwaysMoreItems:${project.properties["alwaysmoreitems_version"]}")
    // https://github.com/Glass-Series/Glass-Brigadier
    modApiInclude("net.glasslauncher.mods:GlassBrigadier:${project.properties["glassbrigadier_version"]}")
    modImplementation("com.mojang:brigadier:1.3.10")

    implementation(kotlin("stdlib-jdk8"))
    testImplementation(kotlin("test"))
}

configurations.all {
    exclude(group = "babric", module = "fabric-loader")
}

tasks.withType<ProcessResources> {
    val resources = mapOf(
        "version" to version
    )

    inputs.properties(resources)

    filesMatching("fabric.mod.json") {
        expand(resources)
    }
}

tasks.withType<GenerateModuleMetadata> {
    enabled = false
}

// ensure that the encoding is set to UTF-8, no matter what the system default is
// this fixes some edge cases with special characters not displaying correctly
// see http://yodaconditions.net/blog/fix-for-java-file-encoding-problems-with-gradle.html
tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

java {
    // Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the "build" task
    // if it is present.
    // If you remove this line, sources will not be generated.
    withSourcesJar()

    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<Jar> {
    from("LICENSE") {
        rename { "${it}_${project.properties["archives_base_name"]}" }
    }
}

publishing {
    repositories {
        mavenLocal()
        if (project.hasProperty("my_maven_username")) {
            maven {
                url = URI("https://maven.example.com")
                credentials {
                    username = "${project.properties["my_maven_username"]}"
                    password = "${project.properties["my_maven_password"]}"
                }
            }
        }
    }

    publications {
        register("mavenJava", MavenPublication::class) {
            artifactId = project.properties["archives_base_name"] as String
            from(components["java"])
        }
    }
}

publisher {
    apiKeys {
        // Modrinth Token
        modrinth(System.getenv("MODRINTH_TOKEN"))
        // GitHub Token
        github(System.getenv("GITHUB_TOKEN"))
    }

    modrinthID.set(project.properties["modrinth_id"] as String)

    versionType.set(project.properties["release_type"] as String)
    changelog.set(file("changelog.md"))

    val modVersion = project.properties["mod_version"] as String
    projectVersion.set(modVersion)
    displayName.set("BetaEdit $modVersion")

    gameVersions.set(listOf(project.properties["minecraft_version"] as String))

    setLoaders("fabric", "babric")
    setCurseEnvironment("client")

    artifact.set(tasks.remapJar)

    disableEmptyJarCheck.set(true)

    val githubRepo = project.properties["github_repo"] as String
    github {
        repo("${project.properties["github_repo_owner"] as String}/$githubRepo")
        tag("$githubRepo-$modVersion")
        target("master")
        draft(false)
    }

    modrinthDepends {
        required("glass-config-api", "stationapi", "fabric-language-kotlin")
        embedded("glass-brigadier")
    }
}

kotlin {
    jvmToolchain(17)
}
kapt {
    keepJavacAnnotationProcessors = true
}
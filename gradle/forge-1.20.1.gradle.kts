import site.siredvin.peripheralium.gradle.mavenDependencies

plugins {
    id("net.neoforged.moddev.legacyforge")
    id("site.siredvin.publishing")
    id("site.siredvin.mod-publishing")
}

val commonProject = project(":core:1.20.1")
baseShaking {
    projectPart.set("forge")
    shake()
}

legacyForge {
    enable { forgeVersion = "1.20.1-${libs.versions.forge.asProvider().get()}" }
    parchment {
        minecraftVersion = libs.versions.parchmentMc.get()
        mappingsVersion = libs.versions.parchment.get()
    }
    validateAccessTransformers.set(true)
    setAccessTransformers(sourceSets.main.map { it.resources.matching { include("META-INF/accesstransformer.cfg") } })
    mods {
        create("smarthome_appliances") { sourceSet(sourceSets.main.get()) }
    }
    runs {
        create("client") {
            client()
            gameDirectory = file("run")
        }
        create("server") {
            server()
            gameDirectory = file("run/server")
            programArgument("--nogui")
        }
        create("data") {
            data()
            gameDirectory = file("run")
            programArguments.addAll(
                "--mod", "smarthome_appliances", "--all", "--output", layout.buildDirectory.dir("datagen").get().asFile.absolutePath,
                "--existing", rootProject.file("projects/core/src/main/resources").absolutePath,
                "--existing", rootProject.file("projects/forge/src/main/resources").absolutePath,
                "--existing", file("src/main/resources").absolutePath,
            )
        }
    }
}

repositories {
    maven("https://thedarkcolour.github.io/KotlinForForge/") { content { includeGroup("thedarkcolour") } }
    maven("https://maven.blamejared.com/") { content { includeGroup("mezz.jei") } }
}
val modImplementation = configurations.getByName("modImplementation")
val modRuntimeOnly = configurations.getByName("modRuntimeOnly")
dependencies {
    implementation(libs.bundles.kotlin)
    implementation(libs.forge.kotlin)
    compileOnly(project(":core:1.20.1"))
    add(modImplementation.name, libs.broccolium.forge)
    add(modRuntimeOnly.name, libs.jei.forge)
    jarJar(libs.broccolium.jjar.forge) { isTransitive = false }
}

tasks.named<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>("compileKotlin") { source(commonProject.sourceSets.main.get().allSource) }
tasks.named<JavaCompile>("compileJava") { source(commonProject.sourceSets.main.get().allSource) }
tasks.named("createMinecraftArtifacts") { dependsOn("stonecutterGenerate") }
tasks.processResources {
    from(commonProject.sourceSets.main.get().resources)
    val versions = mapOf(
        "version" to project.version,
        "file" to mapOf("jarVersion" to project.version),
        "forgeVersion" to libs.versions.forge.asProvider().get(),
        "broccoliumVersion" to libs.versions.broccolium.asProvider().get(),
    )
    inputs.properties(versions)
    inputs.file(project.buildFile)
    filesMatching("META-INF/mods.toml") { expand(versions) }
}
configurations.named("reobfRuntimeElements") {
    extendsFrom(configurations.implementation.get(), modImplementation)
}
publishingShaking {
    shake()
    project.publishing.publications.named<MavenPublication>("maven") {
        mavenDependencies {
            exclude(dependencies.create("site.siredvin:"))
        }
    }
}

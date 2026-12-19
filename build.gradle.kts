plugins {
    java
    id("fabric-loom") version "1.18.4" apply false
    id("net.fabricmc.fabric-loom") version "1.18.4" apply false
    id("org.jetbrains.kotlin.jvm") version "2.4.0" apply false
    id("net.neoforged.moddev.legacyforge") version "2.0.142" apply false
    id("site.siredvin.root") version "0.9.4"
    id("site.siredvin.release") version "0.9.4"
    id("site.siredvin.linting") version "0.9.4"
}

val minecraftVersions = providers.gradleProperty("maintainedMinecraftVersions").get().split(',')

tasks.named("build") {
    dependsOn(minecraftVersions.flatMap { v -> listOf("core", "fabric", "forge").map { ":$it:$v:build" } })
}

subprojectShaking {
    withKotlin.set(true)
    kotlinVersion.set("2.0.0")
}
val config = subprojectShaking
val setupSubproject = subprojectShaking::setupSubproject
val projectGroup = providers.gradleProperty("projectGroup").get()
subprojects {
    if (projectDir.parentFile.name == "versions") {
        val minecraftVersion = name
        extra["minecraftVersion"] = minecraftVersion
        config.javaVersion.set(if (name == "1.20.1") JavaVersion.VERSION_17 else JavaVersion.VERSION_21)
        setupSubproject(this)
        if (path.startsWith(":core:")) pluginManager.apply("net.fabricmc.fabric-loom-companion")
        // Every leaf has the same name; Gradle module identities must still be unique.
        group = "$projectGroup.${path.split(':')[1]}"
        // Only the root can format shared sources outside the node directory.
        extensions.configure<com.diffplug.gradle.spotless.SpotlessExtension> {
            java { target(emptyList<String>()) }
            kotlin { target(emptyList<String>()) }
            kotlinGradle { target(emptyList<String>()) }
        }
        val shared = projectDir.parentFile.parentFile.resolve("src").toPath()
        val local = projectDir.resolve("src")
        val overridden = Spec<FileTreeElement> { entry ->
            val file = entry.file.toPath()
            file.startsWith(shared) && local.resolve(shared.relativize(file).toString()).isFile
        }
        pluginManager.withPlugin("java") {
            extensions.getByType<SourceSetContainer>().configureEach {
                java.exclude(overridden)
                resources.exclude(overridden)
                allJava.exclude(overridden)
                allSource.exclude(overridden)
            }
            tasks.withType<Jar>().configureEach {
                exclude("**/.cache/**")
                dependsOn("stonecutterGenerate")
            }
            tasks.withType<ProcessResources>().configureEach { dependsOn("stonecutterGenerate") }
            val resources = extensions.getByType<SourceSetContainer>().named("main").get().resources
            gradle.projectsEvaluated {
                resources.setSrcDirs(
                    resources.srcDirs.filterNot { it.parentFile.name == "generated" } +
                        listOf(local.resolve("generated/resources"), shared.resolve("generated/resources").toFile()),
                )
            }
        }
        pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
            tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
                compilerOptions.languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_0)
                compilerOptions.apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_0)
                compilerOptions.freeCompilerArgs.add("-Xsuppress-version-warnings")
            }
            extensions.getByType<org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension>().sourceSets.configureEach {
                kotlin.exclude(overridden)
            }
        }
        if (path.startsWith(":fabric:") || path.startsWith(":forge:")) {
            evaluationDependsOn(":core:$minecraftVersion")
            afterEvaluate {
                tasks.named("processResources") { dependsOn(":core:$minecraftVersion:stonecutterGenerate") }
                tasks.withType<Jar>().configureEach { dependsOn(":core:$minecraftVersion:stonecutterGenerate") }
                tasks.named<Jar>("sourcesJar") {
                    from(project(":core:$minecraftVersion").extensions.getByType<SourceSetContainer>().named("main").map { it.allSource })
                    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
                }
            }
        }
        pluginManager.withPlugin("maven-publish") {
            extensions.configure<PublishingExtension> {
                publications.withType<MavenPublication>().configureEach { groupId = projectGroup }
            }
        }
    }
}

githubShaking {
    projectRepo.set("SmartHome-Appliances")
    modBranch.set("multiversion")
    useFabric.set(false)
    useForge.set(false)
    shake()
}

extensions.configure<com.github.breadmoirai.githubreleaseplugin.GithubReleaseExtension> {
    val modVersion = providers.gradleProperty("modVersion")
    tagName.set(modVersion.map { "v$it" })
    releaseName.set(modVersion.map { "SmartHome Appliances $it (1.20.1 / 1.21.1)" })
    overwrite.set(false)
    allowUploadToExisting.set(false)
    gradle.projectsEvaluated {
        for (game in minecraftVersions) {
            for (part in listOf("fabric", "forge")) {
                val leaf = project(":$part:$game")
                val (loader, task) = when {
                    part == "fabric" -> "fabric" to "remapJar"
                    game == "1.20.1" -> "forge" to "reobfJar"
                    else -> "neoforge" to "jar"
                }
                val artifact = leaf.tasks.named(task)
                releaseAssets.from(artifact)
                val notes = leaf.extensions.getByType<org.jetbrains.changelog.ChangelogPluginExtension>()
                notes.version.set(modVersion)
                notes.path.set(rootProject.file("CHANGELOG.md").absolutePath)
                leaf.extensions.configure<com.modrinth.minotaur.ModrinthExtension> {
                    token.set(leaf.extra["modrinthKey"].toString())
                    projectId.set(providers.gradleProperty("MODRINTH_ID"))
                    versionNumber.set("$game-${leaf.version}")
                    versionName.set("$game-${leaf.version}")
                    versionType.set(providers.gradleProperty("MODRINTH_RELEASE_TYPE"))
                    uploadFile.set(artifact)
                    gameVersions.set(listOf(game))
                    loaders.set(listOf(loader))
                    changelog.set(modVersion.map { notes.renderItem(notes.get(it).withHeader(false)) })
                    dependencies {
                        if (part == "fabric") {
                            required.project("fabric-api")
                            required.project("fabric-language-kotlin")
                        } else {
                            required.project("kotlin-for-forge")
                        }
                    }
                }
                leaf.tasks.named("modrinth") { dependsOn("check", artifact) }
            }
        }
    }
}

repositories { mavenCentral() }

spotless {
    java { target("projects/*/src/**/*.java", "projects/*/versions/*/src/**/*.java") }
    kotlin {
        target("projects/*/src/**/*.kt", "projects/*/versions/*/src/**/*.kt")
        // Preserve Stonecutter's block delimiters and the annotations bound to each branch.
        toggleOffOnRegex("""(?ms)^([ \t]*//\? if [^\n]+\{.*?//\? \}[ \t]*$)""")
    }
    kotlinGradle { target("*.gradle.kts", "gradle/*.gradle.kts", "projects/*/*.gradle.kts") }
}

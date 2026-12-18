import site.siredvin.peripheralium.gradle.mavenDependencies

@Suppress("DSL_SCOPE_VIOLATION")
plugins {
    id("site.siredvin.publishing")
    id("site.siredvin.mod-publishing")
    id("site.siredvin.neoforge")
}

baseShaking {
    projectPart.set("forge")
    shake()
}

neoforgeShaking {
    commonProjectName.set("core:1.21.1")
    useAT.set(true)
    extraRawVersionMappings.set(
        mapOf(
            "broccolium" to libs121.versions.broccolium.asProvider().get(),
        ),
    )
    shake()
}

repositories {
    maven {
        name = "Kotlin for Forge"
        url = uri("https://thedarkcolour.github.io/KotlinForForge/")
        content {
            includeGroup("thedarkcolour")
        }
    }
    // location of the maven that hosts JEI files since January 2023
    maven {
        name = "Jared's maven"
        url = uri("https://maven.blamejared.com/")
        content {
            includeGroup("mezz.jei")
        }
    }
}

dependencies {
    implementation(libs121.bundles.kotlin)
    implementation(libs121.forge.kotlin)
    implementation(libs121.broccolium.forge) { isTransitive = false }
    jarJar(libs121.broccolium.jjar.forge) { isTransitive = false }
    runtimeOnly(libs121.jei.forge)
}

neoForge {
    runs.named("data") {
        programArguments.set(
            listOf(
                "--mod", "smarthome_appliances", "--all", "--output", layout.buildDirectory.dir("datagen").get().asFile.absolutePath,
                "--existing", rootProject.file("projects/core/src/main/resources").absolutePath,
                "--existing", rootProject.file("projects/forge/src/main/resources").absolutePath,
                "--existing", file("src/main/resources").absolutePath,
            ),
        )
    }
    parchment {
        minecraftVersion = libs121.versions.parchmentMc.get()
        mappingsVersion = libs121.versions.parchment.get()
    }
}

publishingShaking {
    shake()
    project.publishing {
        publications {
            named<MavenPublication>("maven") {
                mavenDependencies {
                    exclude(dependencies.create("site.siredvin:"))
                }
            }
        }
    }
}

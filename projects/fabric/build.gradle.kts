import site.siredvin.peripheralium.gradle.mavenDependencies

@Suppress("DSL_SCOPE_VIOLATION")
plugins {
    id("site.siredvin.fabric")
    id("site.siredvin.publishing")
    id("site.siredvin.mod-publishing")
}

val minecraftVersion = sc.current.version
val is121 = sc.current.parsed >= "1.21"

baseShaking {
    projectPart.set("fabric")
    integrationRepositories.set(true)
    shake()
}

fabricShaking {
    commonProjectName.set("core:$minecraftVersion")
    accessWidener.set(rootProject.file("projects/core/src/main/resources/smarthome_appliances.accesswidener"))
    extraRawVersionMappings.set(
        mapOf(
            "game" to minecraftVersion,
            "targetJava" to if (is121) "21" else "17",
            "broccolium" to if (is121) libs121.versions.broccolium.asProvider().get() else libs.versions.broccolium.asProvider().get(),
        ),
    )
    stablePlayer.convention(true)
    shake()
}

loom.runs.named("data") {
    property("fabric-api.datagen.output-dir", layout.buildDirectory.dir("datagen").get().asFile.absolutePath)
}

dependencies {
    implementation(if (is121) libs121.bundles.kotlin else libs.bundles.kotlin)

    modImplementation(if (is121) libs121.bundles.fabric.core else libs.bundles.fabric.core)
    val broccolium = if (is121) libs121.broccolium.fabric else libs.broccolium.fabric
    modImplementation(broccolium) { isTransitive = false }
    include(broccolium) { isTransitive = false }
    modRuntimeOnly(if (is121) libs121.rei.fabric else libs.rei.fabric) {
        exclude("net.fabricmc.fabric-api")
        exclude("net.fabricmc", "fabric-loader")
    }
}

publishingShaking {
    shake()
    project.publishing {
        publications {
            named<MavenPublication>("maven") {
                mavenDependencies {
                    exclude(project.dependencies.create("site.siredvin:"))
                }
            }
        }
    }
}

@Suppress("DSL_SCOPE_VIOLATION")
plugins {
    id("site.siredvin.vanilla")
    id("site.siredvin.publishing")
}

val is121 = sc.current.parsed >= "1.21"

baseShaking {
    projectPart.set("common")
    shake()
}

vanillaShaking {
    accessWideners.add(rootProject.file("projects/core/src/main/resources/smarthome_appliances-common.accesswidener").absolutePath)
    accessWideners.add(rootProject.file("projects/core/src/main/resources/smarthome_appliances.accesswidener").absolutePath)
    shake()
}

dependencies {
    implementation(if (is121) libs121.bundles.kotlin else libs.bundles.kotlin)
    implementation(if (is121) libs121.broccolium.core else libs.broccolium.core)
    api(if (is121) libs121.common.config else libs.common.config)
}

publishingShaking { shake() }

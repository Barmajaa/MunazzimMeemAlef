import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    implementation(project(":shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.compose.components.resources)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

tasks.processResources {
    from(rootProject.file("designs/MunazzimMeemAlef.ico"))
}

compose.desktop {
    application {
        mainClass = "com.barmajaa.munazzimmeemalef.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Deb)
            packageName = "MunazzimMeemAlef"
            packageVersion = project.version.toString()
            description = "Offline-first productivity planner for tasks, ideas, career opportunities, and time tracking"
            vendor = "Barmajaa"

            windows {
                iconFile.set(
                    rootProject.layout.projectDirectory.file(
                        "designs/MunazzimMeemAlef.ico",
                    ),
                )
                shortcut = true
                menu = true
            }

            linux {
                packageName = "munazzim-meem-alef"
                shortcut = true
                appCategory = "Office"
            }
        }
    }
}
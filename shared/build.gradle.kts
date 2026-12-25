import java.util.zip.ZipFile
import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.bundling.Jar

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.sqldelight)
}

abstract class VerifyNoBundledFontFiles : DefaultTask() {
    @get:InputFile
    abstract val archiveFile: RegularFileProperty

    @TaskAction
    fun verify() {
        val archive = archiveFile.get().asFile
        val bundledFonts = ZipFile(archive).use { zip ->
            zip.entries().asSequence()
                .map { it.name }
                .filter { entry ->
                    val normalizedEntry = entry.lowercase()
                    !normalizedEntry.endsWith("/") && (
                        "/font/" in normalizedEntry ||
                            listOf(".otf", ".woff", ".woff2", ".ttf", ".ttc", ".otc")
                                .any(normalizedEntry::endsWith)
                        )
                }
                .toList()
        }
        check(bundledFonts.isEmpty()) {
            "Font resources must not be distributed in ${archive.name}: ${bundledFonts.joinToString()}"
        }
    }
}

kotlin {
    jvmToolchain(25)
    jvm()
    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.material.icons.extended)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.sqldelight.runtime)
        }
        jvmMain.dependencies {
            implementation(libs.sqldelight.sqlite.driver)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmTest.dependencies {
            implementation(libs.kotlin.testJunit)
            implementation(libs.sqldelight.sqlite.driver)
            implementation(compose.desktop.uiTestJUnit4)
            implementation(compose.desktop.currentOs)
        }
    }
}

sqldelight {
    databases {
        create("AppDatabase") {
            packageName.set("com.barmajaa.munazzimmeemalef.data.database")
            dialect("app.cash.sqldelight:sqlite-3-38-dialect:${libs.versions.sqldelight.get()}")
            schemaOutputDirectory.set(file("src/commonMain/sqldelight/databases"))
            verifyMigrations.set(true)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.barmajaa.munazzimmeemalef.resources"
}

tasks.withType<Jar>().configureEach {
    exclude("**/font/**", "**/*.otf", "**/*.woff", "**/*.woff2", "**/*.ttf", "**/*.ttc", "**/*.otc")
}

val jvmJar = tasks.named<Jar>("jvmJar")
val verifyNoBundledFontFiles = tasks.register<VerifyNoBundledFontFiles>("verifyNoBundledFontFiles") {
    group = "verification"
    description = "Verifies that proprietary font files are not included in the shared JVM artifact."
    dependsOn(jvmJar)
    archiveFile.set(jvmJar.flatMap { it.archiveFile })
}

tasks.named("check") {
    dependsOn(verifyNoBundledFontFiles)
}
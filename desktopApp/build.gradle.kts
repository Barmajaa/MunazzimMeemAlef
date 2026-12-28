import java.io.ByteArrayInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import javax.imageio.ImageIO
import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

abstract class GenerateLinuxPackageIcon : DefaultTask() {
    @get:InputFile
    abstract val sourceIcon: RegularFileProperty

    @get:OutputFile
    abstract val outputIcon: RegularFileProperty

    @TaskAction
    fun generate() {
        val sourceFile = sourceIcon.get().asFile
        val iconBytes = sourceFile.readBytes()
        val icon = ByteBuffer.wrap(iconBytes).order(ByteOrder.LITTLE_ENDIAN)
        require(iconBytes.size >= 22 && icon.getShort(0) == 0.toShort() && icon.getShort(2) == 1.toShort())
        require((icon.getShort(4).toInt() and 0xFFFF) > 0) { "MunazzimMeemAlef.ico contains no images" }

        val imageSize = icon.getInt(14)
        val imageOffset = icon.getInt(18)
        require(imageSize > 0 && imageOffset >= 22 && imageOffset + imageSize <= iconBytes.size) {
            "MunazzimMeemAlef.ico contains an invalid image entry"
        }
        val image = checkNotNull(ImageIO.read(ByteArrayInputStream(iconBytes, imageOffset, imageSize))) {
            "MunazzimMeemAlef.ico does not contain a supported image"
        }
        val outputFile = outputIcon.get().asFile
        outputFile.parentFile.mkdirs()
        check(ImageIO.write(image, "png", outputFile)) { "Could not write the Linux package icon" }
    }
}

abstract class ValidateDebMaintainerEmail : DefaultTask() {
    @get:Input
    abstract val maintainerEmail: Property<String>

    @TaskAction
    fun validate() {
        val email = maintainerEmail.get().trim()
        require(Regex("""^[^@\s<>]+@[^@\s<>]+\.[^@\s<>]+$""").matches(email)) {
            "Set a valid Debian maintainer email with -PdebMaintainerEmail=<email> before building the DEB package"
        }
    }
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
    from(rootProject.file("LICENSE"))
}

val linuxPackageIcon = layout.buildDirectory.file("generated/distribution/MunazzimMeemAlef.png")
val debMaintainerEmail = providers.gradleProperty("debMaintainerEmail")
val validateDebMaintainerEmail = tasks.register<ValidateDebMaintainerEmail>("validateDebMaintainerEmail") {
    maintainerEmail.set(debMaintainerEmail.orElse(""))
}
val generateLinuxPackageIcon = tasks.register<GenerateLinuxPackageIcon>("generateLinuxPackageIcon") {
    sourceIcon.set(rootProject.layout.projectDirectory.file("designs/MunazzimMeemAlef.ico"))
    outputIcon.set(linuxPackageIcon)
}

tasks.matching { it.name == "packageDeb" }.configureEach {
    dependsOn(generateLinuxPackageIcon)
    dependsOn(validateDebMaintainerEmail)
}

tasks.matching { it.name == "createRuntimeImage" }.configureEach {
    val runtimeImageDirectory = layout.buildDirectory.dir("compose/tmp/main/runtime")
    doLast {
        if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) {
            val runtimeImage = runtimeImageDirectory.get().asFile.toPath()
            val paths = Files.walk(runtimeImage)
            try {
                paths.filter { Files.isSymbolicLink(it) }.forEach { link ->
                    val target = link.parent.resolve(Files.readSymbolicLink(link)).normalize()
                    check(target.startsWith(runtimeImage) && Files.isRegularFile(target)) {
                        "Unexpected jlink symlink: $link"
                    }
                    val content = Files.readAllBytes(target)
                    Files.delete(link)
                    Files.write(link, content)
                }
            } finally {
                paths.close()
            }
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.barmajaa.munazzimmeemalef.MainKt"
        jvmArgs += listOf("--enable-native-access=ALL-UNNAMED")

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Deb)
            modules("java.sql")
            packageName = "MunazzimMeemAlef"
            packageVersion = project.version.toString()
            description = "Offline-first productivity planner for tasks, ideas, career opportunities, and time tracking"
            vendor = "Barmajaa"
            licenseFile.set(rootProject.file("LICENSE"))

            windows {
                perUserInstall = true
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
                debMaintainer = debMaintainerEmail.orNull?.trim() ?: "Unknown"
                iconFile.set(linuxPackageIcon)
                shortcut = true
                appCategory = "Office"
            }
        }
    }
}
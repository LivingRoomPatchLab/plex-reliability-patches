import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.OutputMode
import com.android.tools.r8.utils.ArchiveResourceProvider
import ru.vyarus.gradle.plugin.animalsniffer.AnimalSniffer

plugins {
    // Fails the build if the patches file uses JDK APIs that do not exist on Android.
    alias(libs.plugins.animalsniffer)
}

group = "community.plexreliability"

patches {
    // TODO: Update this section with your project details.
    about {
        name = "Plex Reliability - Community"
        description = "Version-gated Plex TV reliability and separately gated modern cleanup, privacy and optional tuning"
        source = providers.gradleProperty("releaseRepository")
            .orElse(providers.environmentVariable("GITHUB_REPOSITORY"))
            .map { require(Regex("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+").matches(it)); "https://github.com/$it" }
            .getOrElse("urn:plex-reliability:unpublished")
        author = "Plex Reliability contributors"
        contact = "na"
        website = "na"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)

    // Android API level 26 is the minimum API the patches are compiled for (see buildAndroid).
    signature(libs.android.api.signature) { artifact { type = "signature" } }
}

animalsniffer {
    // Checking only the compiled sources would miss bundled dependencies,
    // so the whole patches file is checked by checkAndroidApi below.
    sourceSets = emptyList()
}

tasks {
    val patchesFile = jar.flatMap { it.archiveFile }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        argumentProviders.add(CommandLineArgumentProvider {
            listOf(patchesFile.get().asFile.absolutePath)
        })
    }

    // Runs D8 on every class in the patches file (the patches and all bundled dependencies)
    // but outputs class files instead of dex, so the check sees the code as it runs on Android,
    // after D8 has replaced methods it backports such as List.of() and Optional.isEmpty().
    val desugarPatchesClasses = register("desugarPatchesClasses") {
        val classpath = sourceSets["main"].compileClasspath
        val output = layout.buildDirectory.file("animalsniffer/patches-desugared.jar")

        inputs.file(patchesFile)
        inputs.files(classpath)
        outputs.file(output)

        doLast {
            val patchesPath = patchesFile.get().asFile.toPath()
            val outputPath = output.get().asFile.toPath()

            D8.run(
                D8Command.builder()
                    .addProgramResourceProvider(ArchiveResourceProvider.fromArchive(patchesPath, true))
                    .addClasspathFiles(classpath.files.filter { it.exists() }.map { it.toPath() })
                    .setMode(CompilationMode.DEBUG)
                    .setMinApiLevel(26)
                    .setOutput(outputPath, OutputMode.ClassFile)
                    .build()
            )
        }
    }

    val extractPatchesClasses = register<Sync>("extractPatchesClasses") {
        from(desugarPatchesClasses.map { zipTree(it.outputs.files.singleFile) }) {
            include("**/*.class")
        }
        into(layout.buildDirectory.dir("animalsniffer/patches-classes"))
    }

    val checkAndroidApi = register<AnimalSniffer>("checkAndroidApi") {
        description = "Checks that the patches file only uses APIs available on Android."
        group = "verification"

        source(extractPatchesClasses)
        classpath = sourceSets["main"].compileClasspath
        animalsnifferSignatures = configurations["signature"]
        animalsnifferClasspath = configurations["animalsniffer"]
        // Only used to show source lines in the report.
        sourcesDirs = sourceSets["main"].allSource.sourceDirectories
        reports.text.outputLocation = layout.buildDirectory.file("reports/animalsniffer/patches.text")
        reports.csv.outputLocation = layout.buildDirectory.file("reports/animalsniffer/patches.csv")
    }

    check {
        dependsOn(checkAndroidApi)
    }

    // buildAndroid does not depend on check.
    named("buildAndroid") {
        dependsOn(checkAndroidApi)
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}

dependencies {
    testImplementation(libs.morphe.patcher)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
tasks.test {
    useJUnitPlatform()
    maxHeapSize = "160m"
    maxParallelForks = 1
    jvmArgs("-XX:ActiveProcessorCount=2")
}

// Raw DEX extension, not a ZIP renamed to .mpe. Only owned app helpers enter the app.
val privacyExtension = tasks.register("privacyExtension") {
    dependsOn(tasks.named("compileJava"))
    val helpers = listOf("NetworkPrivacy", "DecoderRate").map {
        layout.buildDirectory.file("classes/java/main/community/plexreliability/extension/$it.class")
    }
    val output = layout.buildDirectory.file("generated/privacy-resources/extensions/privacy.mpe")
    inputs.files(helpers)
    outputs.file(output)
    doLast {
        val dexDir = layout.buildDirectory.dir("privacy-dex").get().asFile
        dexDir.mkdirs()
        D8.run(D8Command.builder()
            .addProgramFiles(helpers.map { it.get().asFile.toPath() })
            .setMode(CompilationMode.RELEASE)
            .setMinApiLevel(24)
            .setOutput(dexDir.toPath(), OutputMode.DexIndexed)
            .build())
        val target = output.get().asFile
        target.parentFile.mkdirs()
        dexDir.resolve("classes.dex").copyTo(target, overwrite = true)
    }
}
sourceSets["main"].resources.srcDir(layout.buildDirectory.dir("generated/privacy-resources"))
tasks.named("processResources") { dependsOn(privacyExtension) }
// sourcesJar also consumes main resources during the complete release/generator lifecycle.
tasks.named("sourcesJar") { dependsOn(privacyExtension) }
tasks.withType<Jar>().configureEach {
    from(rootProject.file("LICENSE"))
    from(rootProject.file("NOTICE"))
    from(rootProject.file("licenses")) { into("licenses") }
}

// Keep Java fixture bytecode aligned with the plugin's Kotlin/JVM 11 target.
tasks.withType<JavaCompile>().configureEach {
    options.release.set(11)
}

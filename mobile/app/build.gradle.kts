import java.io.File
import java.io.FileInputStream
import java.util.Properties
import javax.inject.Inject

import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.UntrackedTask
import org.gradle.process.ExecOperations

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.aboutlibraries.android)
    id("com.google.dagger.hilt.android")
    kotlin("plugin.serialization") version "2.0.21"
}

// ── Local properties ──────────────────────────────────────────────────

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")

    if (file.exists()) {
        FileInputStream(file).use {
            load(it)
        }
    }
}

// ── Android configuration ─────────────────────────────────────────────

android {

    namespace = "com.sadaqahcode.muslimlauncher"

    ndkVersion = "28.2.13676358"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.sadaqahcode.muslimlauncher"

        minSdk = 24
        targetSdk = 37

        versionCode = 261211
        versionName = "1.26.34"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    // ── Signing ───────────────────────────────────────────────────────

    signingConfigs {
        create("release") {
            storeFile = file(
                localProperties.getProperty("RELEASE_STORE_FILE") ?: ""
            )

            storePassword =
                localProperties.getProperty("RELEASE_STORE_PASSWORD") ?: ""

            keyAlias =
                localProperties.getProperty("RELEASE_KEY_ALIAS") ?: ""

            keyPassword =
                localProperties.getProperty("RELEASE_KEY_PASSWORD") ?: ""
        }
    }

    // ── Build types ───────────────────────────────────────────────────

    buildTypes {
        release {
            buildConfigField("boolean", "DEBUG", "false")

            isMinifyEnabled = true
            isShrinkResources = true

            optimization {
                // R8 optimization is enabled by default.
            }

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro",
            )

            signingConfig =
                signingConfigs.getByName("release")
        }

        debug {
            buildConfigField("boolean", "DEBUG", "true")

            // Use the release signing configuration for FCM.
            signingConfig =
                signingConfigs.getByName("release")
        }
    }

    // ── Java compatibility ────────────────────────────────────────────

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17

        // Backport supported Java APIs, including java.time,
        // to devices running Android below API 26.
        isCoreLibraryDesugaringEnabled = true
    }

    // ── Dependency resolution ─────────────────────────────────────────

    configurations.all {
        resolutionStrategy {
            force(
                "org.jetbrains.kotlin:kotlin-metadata-jvm:2.4.21"
            )
        }
    }

    // ── Build features ────────────────────────────────────────────────

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // ── Packaging ─────────────────────────────────────────────────────

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

// ── Rust native security ──────────────────────────────────────────────

@UntrackedTask(
    because = "Cargo manages native build fingerprints and incremental compilation"
)
abstract class BuildRustSecurityTask : DefaultTask() {

    @get:Internal
    abstract val crateDirectory: DirectoryProperty

    @get:Internal
    abstract val localPropertiesFile: RegularFileProperty

    @get:Internal
    abstract val ndkDirectory: DirectoryProperty

    @get:Internal
    abstract val cargoTargetDirectory: DirectoryProperty

    @get:Input
    abstract val minSdkVersion: Property<Int>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @get:Inject
    abstract val execOperations: ExecOperations

    @TaskAction
    fun buildNativeLibrary() {

        val properties = Properties().apply {
            val file = localPropertiesFile.get().asFile

            if (file.exists()) {
                file.inputStream().use {
                    load(it)
                }
            }
        }

        // Empty -> fail closed at runtime.
        val hmacKey = properties.getProperty("HMACK") ?: ""

        // Resolve Cargo independently of the IDE process PATH.
        val cargoHome = System.getenv("CARGO_HOME")
            ?.let { File(it) }
            ?: File(System.getProperty("user.home"), ".cargo")

        val cargoBinDirectory = File(cargoHome, "bin")
        val cargoExecutable = File(cargoBinDirectory, "cargo")

        val executable = if (cargoExecutable.isFile) {
            cargoExecutable.absolutePath
        } else {
            "cargo"
        }

        val path = listOf(
            cargoBinDirectory.absolutePath,
            System.getenv("PATH").orEmpty(),
        ).joinToString(File.pathSeparator)

        val output = outputDirectory.get().asFile

        output.mkdirs()

        execOperations.exec {

            workingDir(crateDirectory.get().asFile)

            // Provide the key only to the native build process.
            environment("HMACK", hmacKey)

            environment(
                "ANDROID_NDK_HOME",
                ndkDirectory.get().asFile.absolutePath,
            )

            environment(
                "CARGO_TARGET_DIR",
                cargoTargetDirectory.get().asFile.absolutePath,
            )

            environment("PATH", path)

            commandLine(
                executable,
                "ndk",
                "--platform",
                minSdkVersion.get().toString(),
                "-t",
                "arm64-v8a",
                "-t",
                "armeabi-v7a",
                "-t",
                "x86_64",
                "-t",
                "x86",
                "-o",
                output.absolutePath,
                "build",
                "--release",
                "--locked",
            )
        }
    }
}

// ── Native build variants ─────────────────────────────────────────────

androidComponents {

    val nativeCrateDirectory =
        rootProject.layout.projectDirectory.dir("native/security")

    val propertiesFile =
        rootProject.layout.projectDirectory.file("local.properties")

    val androidNdkDirectory =
        sdkComponents.ndkDirectory

    val appBuildDirectory =
        project.layout.buildDirectory

    onVariants(selector().all()) { variant ->

        val variantName = variant.name

        val taskSuffix = variantName.replaceFirstChar {
            it.uppercaseChar()
        }

        val nativeBuildTask =
            tasks.register<BuildRustSecurityTask>(
                "build${taskSuffix}RustSecurity"
            ) {

                group = "build"

                description =
                    "Build Rust security library for $variantName"

                crateDirectory.set(nativeCrateDirectory)

                localPropertiesFile.set(propertiesFile)

                ndkDirectory.set(androidNdkDirectory)

                minSdkVersion.set(variant.minSdk.apiLevel)

                cargoTargetDirectory.set(
                    appBuildDirectory.dir(
                        "rust/security/$variantName/target"
                    )
                )

                outputDirectory.set(
                    appBuildDirectory.dir(
                        "generated/jniLibs/security/$variantName"
                    )
                )
            }

        requireNotNull(variant.sources.jniLibs)
            .addGeneratedSourceDirectory(
                nativeBuildTask,
                BuildRustSecurityTask::outputDirectory,
            )
    }
}

// ── Dependencies ──────────────────────────────────────────────────────

dependencies {

    // ── Java API compatibility ────────────────────────────────────────

    coreLibraryDesugaring(libs.desugar.jdk.libs)

    // ── Core / Lifecycle ──────────────────────────────────────────────

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // ── Compose ───────────────────────────────────────────────────────

    implementation(platform(libs.androidx.compose.bom))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)

    // ── Navigation ────────────────────────────────────────────────────

    implementation(libs.androidx.navigation.compose)

    // ── Coroutines ────────────────────────────────────────────────────

    implementation(libs.kotlinx.coroutines.android)

    // ── Date / Time ───────────────────────────────────────────────────

    // The JVM implementation relies on java.time.
    // Core library desugaring supports Android below API 26.
    implementation(libs.kotlinx.datetime)

    // ── Networking ────────────────────────────────────────────────────

    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // ── Serialization ─────────────────────────────────────────────────

    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation("com.squareup.retrofit2:converter-kotlinx-serialization:3.0.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")

    // ── Dependency injection ──────────────────────────────────────────

    implementation(libs.hilt.lifecycle.viewmodel.compose)
    implementation("com.google.dagger:hilt-android:2.59.2")

    ksp("com.google.dagger:hilt-android-compiler:2.59.2")
    ksp("org.jetbrains.kotlin:kotlin-metadata-jvm:2.4.21")

    // ── Persistence / Room ────────────────────────────────────────────

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)

    ksp(libs.androidx.room.compiler)

    // ── Persistence / DataStore ────────────────────────────────────────

    implementation(libs.androidx.datastore.preferences)

    // ── Background work ───────────────────────────────────────────────

    implementation(libs.androidx.work.runtime.ktx)

    // ── Location ──────────────────────────────────────────────────────

    implementation("com.google.android.gms:play-services-location:21.4.0")

    // ── Image loading ─────────────────────────────────────────────────

    implementation("io.coil-kt.coil3:coil-compose:3.5.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.5.0")

    // ── UI / Material ─────────────────────────────────────────────────

    implementation(libs.androidx.ui)
    implementation(libs.material)

    // ── UI / Dynamic colors ────────────────────────────────────────────

    implementation("com.materialkolor:material-color-utilities:6.0.0")
    implementation("com.materialkolor:material-kolor-material3:6.0.0")

    // ── UI / Scrollbar ────────────────────────────────────────────────

    implementation("com.github.nanihadesuka:LazyColumnScrollbar:2.2.0")

    // ── UI / Onboarding ───────────────────────────────────────────────

    implementation("io.github.tharukack:guidekit:1.2.0")

    // ── UI / Open source licenses ─────────────────────────────────────

    implementation(libs.aboutlibraries.compose.m3)

    // ── Logging ────────────────────────────────────────────────────────

    implementation("com.flagodna:debugprint:0.1.1")

    // ── Unit tests ────────────────────────────────────────────────────

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)

    // ── Instrumentation tests ─────────────────────────────────────────

    androidTestImplementation(platform(libs.androidx.compose.bom))

    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    // ── Debug tools ───────────────────────────────────────────────────

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// ── Open source libraries ─────────────────────────────────────────────

aboutLibraries {
    collect {
        configPath = file("../config")
    }
}
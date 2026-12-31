import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp)
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.roborazzi)
}

kotlin {
    android {
        namespace = "com.da.golink.shared"
        compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }
        minSdk = 24
        androidResources.enable = true
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    }

    jvm("desktop") {
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    }

    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "GoLinkShared"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.animation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.resources)
            implementation(libs.compose.preview)
            implementation(libs.roborazzi.annotations)
            implementation(libs.navigationevent.compose)
            implementation(libs.haze.core)
            implementation(libs.haze.glass)
            implementation(libs.lifecycle.viewmodel)
            implementation(libs.lifecycle.compose.viewmodel)
            implementation(libs.lifecycle.compose.runtime)
            implementation(libs.coroutines.core)
        }

        getByName("desktopTest").dependencies {
            implementation(kotlin("test"))
            implementation(libs.roborazzi.compose.desktop.preview.scanner.support)
            implementation(libs.composable.preview.scanner)
            implementation("junit:junit:4.13.2")
        }
    }
}

@OptIn(com.github.takahirom.roborazzi.ExperimentalRoborazziApi::class)
roborazzi {
    generateComposePreviewDesktopTests {
        enable = true
        packages = listOf("com.da.golink")
        includePrivatePreviews = true
        annotationFilter = com.github.takahirom.roborazzi.AnnotationFilter.Filter.RoboPreviewInclude
        targetName = "desktop"
    }
}

compose.resources {
    packageOfResClass = "com.da.golink.resources"
}

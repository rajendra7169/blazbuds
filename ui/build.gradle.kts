plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    jvmToolchain(21)

    android {
        namespace = "com.blazify.buds.ui"
        compileSdk = 37
        minSdk = 26
        androidResources { enable = true }
    }

    // Linux, Windows and macOS.
    jvm()

    // The iPhone app: the same screens, linked into the Xcode app as one framework.
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.all {
            // Kotlin/Native 2.4.21's release devirtualisation can replace a coroutine call on Job with
            // ThrowInvalidReceiverTypeException, dropping the link just as it connects.
            freeCompilerArgs += listOf("-Xdisable-phases=Devirtualization")
        }
        target.binaries.framework {
            baseName = "BlazbudsKit"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":core"))
            api(compose.runtime)
            api(compose.foundation)
            api(compose.material3)
            api(compose.ui)
            implementation(compose.components.resources)
            implementation(libs.coroutines.core)
            implementation(libs.settings)
            implementation(libs.settings.no.arg)
        }
        androidMain.dependencies {
            // The phone's back gesture.
            implementation(libs.activity.compose)
        }
        jvmTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.settings.test)
            implementation(libs.zxing.core)
            @OptIn(org.jetbrains.compose.ExperimentalComposeLibrary::class)
            implementation(compose.uiTest)
            implementation(compose.desktop.currentOs)
        }
    }
}

compose.resources {
    packageOfResClass = "com.blazify.buds.ui.resources"
}

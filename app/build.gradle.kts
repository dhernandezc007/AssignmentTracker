plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.assignmenttracker"
    compileSdk {
        version = release(37)
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.dhernandez.assignmenttracker"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // SEC-0-1: Login/SignUp are placeholders, not authentication. They are off the
        // launch path in every build, and in release they also refuse to open.
        buildConfigField("boolean", "AUTH_ENABLED", "false")
        // The one hard-coded demo account (SEC-0-1). Empty here, so release builds don't
        // contain it; set in debug only, until real sign-in replaces it.
        buildConfigField("String", "DEMO_EMAIL", "\"\"")
        buildConfigField("String", "DEMO_PASSWORD", "\"\"")

        // Room writes the schema JSON here; it is committed (architecture §3.2).
        javaCompileOptions {
            annotationProcessorOptions {
                arguments += mapOf("room.schemaLocation" to "$projectDir/schemas")
            }
        }
    }

    buildTypes {
        debug {
            // Debug only: Home shows the account button, and Log In accepts the demo account
            // below. Release keeps both off (AUTH_ENABLED = false, no demo account).
            buildConfigField("boolean", "AUTH_ENABLED", "true")
            buildConfigField("String", "DEMO_EMAIL", "\"estudiante@example.com\"")
            buildConfigField("String", "DEMO_PASSWORD", "\"milpa123\"")
        }
        release {
            buildConfigField("boolean", "AUTH_ENABLED", "false")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity)
    implementation(libs.core)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.recyclerview)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.arch.core.testing)

    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.test.core)
    androidTestImplementation(libs.arch.core.testing)
}

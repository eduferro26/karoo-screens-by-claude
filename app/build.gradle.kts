plugins {
    id("com.android.application")
}

android {
    namespace = "io.github.eduferro26.karooscreens"
    compileSdk = 37

    defaultConfig {
        applicationId = "io.github.eduferro26.karooscreens"
        minSdk = 26
        targetSdk = 35
        // Cada compilación de GitHub sube el número, así se instala encima de la anterior.
        val ciBuild = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 0
        versionCode = 1 + ciBuild
        versionName = if (ciBuild > 0) "0.1.0-b$ciBuild" else "0.1.0"
    }

    signingConfigs {
        // Clave antigua y pública. Ya no basta para publicar: firmar.sh pone encima la nueva, que no
        // está en el repositorio, y necesita esta para demostrar el cambio.
        create("sideload") {
            storeFile = file("sideload.keystore")
            storePassword = "karooscreens"
            keyAlias = "sideload"
            keyPassword = "karooscreens"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("sideload")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
        // Robolectric baja Android por su cuenta; Maven Central a veces lo rechaza por saturación.
        unitTests.all {
            it.systemProperty(
                "robolectric.dependency.repo.url",
                "https://maven-central.storage-download.googleapis.com/maven2",
            )
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
    }
}

dependencies {
    implementation("io.hammerhead:karoo-ext:1.1.9")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16")
}

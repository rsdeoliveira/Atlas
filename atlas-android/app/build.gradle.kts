import org.gradle.api.GradleException

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val releaseSigningPropertyNames = listOf(
    "ATLAS_STORE_FILE",
    "ATLAS_STORE_PASSWORD",
    "ATLAS_KEY_ALIAS",
    "ATLAS_KEY_PASSWORD"
)

val releaseSigningProperties = releaseSigningPropertyNames.associateWith { name ->
    providers.gradleProperty(name).orNull?.takeIf { it.isNotBlank() }
}

val missingReleaseSigningProperties = releaseSigningPropertyNames.filter { name ->
    releaseSigningProperties[name] == null
}

val validateReleaseSigning = tasks.register("validateReleaseSigning") {
    group = "verification"
    description = "Verifica as propriedades necessárias para assinar o Release."

    val missingPropertiesForTask = missingReleaseSigningProperties.toList()

    inputs.property(
        "missingReleaseSigningProperties",
        missingPropertiesForTask
    )

    doLast {
        if (missingPropertiesForTask.isNotEmpty()) {
            throw GradleException(
                "Não é possível gerar o Release assinado. " +
                    "Configure as propriedades Gradle ausentes: " +
                    missingPropertiesForTask.joinToString(", ")
            )
        }
    }
}

android {
    namespace = "br.com.atlas.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "br.com.atlas.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (missingReleaseSigningProperties.isEmpty()) {
            maybeCreate("release").apply {
                storeFile = file(
                    releaseSigningProperties.getValue("ATLAS_STORE_FILE")!!
                )
                storePassword =
                    releaseSigningProperties.getValue("ATLAS_STORE_PASSWORD")!!
                keyAlias =
                    releaseSigningProperties.getValue("ATLAS_KEY_ALIAS")!!
                keyPassword =
                    releaseSigningProperties.getValue("ATLAS_KEY_PASSWORD")!!
            }
        }
    }

    buildTypes {
        release {
            if (missingReleaseSigningProperties.isEmpty()) {
                signingConfig = signingConfigs.getByName("release")
            }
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
    buildFeatures {
        compose = true
    }
}

androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        variant.lifecycleTasks.registerPreBuild(validateReleaseSigning)
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material:material-icons-extended")
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    // Room - banco de dados local
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    testImplementation("net.sf.kxml:kxml2:2.3.0")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

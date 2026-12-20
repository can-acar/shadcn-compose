plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}

group = "io.github.can-acar"
version = "0.1.0"

android {
    namespace = "io.github.canacar.shadcn"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all { it.jvmArgs("-Duser.language=en", "-Duser.country=US") }
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

androidComponents {
    beforeVariants(selector().withBuildType("release")) {
        (it as com.android.build.api.variant.HasUnitTestBuilder).enableUnitTest = false
    }
}

kotlin {
    jvmToolchain(17)
    explicitApi()
}

dependencies {
    api(platform(libs.compose.bom))
    api(libs.compose.foundation)
    api(libs.icons.lucide)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}

val materialYasak = tasks.register("checkNoMaterial") {
    val siniflar = configurations.named("releaseRuntimeClasspath")
    inputs.files(siniflar)
    doLast {
        val material = siniflar.get().incoming.resolutionResult.allComponents
            .mapNotNull { it.moduleVersion }
            .filter { it.group.startsWith("androidx.compose.material") }
        check(material.isEmpty()) { "Material dependency found: ${material.joinToString()}" }
    }
}

tasks.named("check") { dependsOn(materialYasak) }

publishing {
    publications {
        register<MavenPublication>("release") {
            artifactId = "shadcn-compose"
            afterEvaluate { from(components["release"]) }
        }
    }
    repositories {
        val kullanici = providers.gradleProperty("gpr.user").orNull
        val anahtar = providers.gradleProperty("gpr.key").orNull
        val depo = providers.gradleProperty("gpr.repo").orNull
        if (kullanici != null && anahtar != null && depo != null) {
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/$depo")
                credentials {
                    username = kullanici
                    password = anahtar
                }
            }
        }
    }
}

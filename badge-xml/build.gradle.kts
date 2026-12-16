import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    alias(libs.plugins.android.library)
    `maven-publish`
}

android {
    namespace = "io.github.vivekkumar9798.badge.xml"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 24
        aarMetadata {
            minCompileSdk = 34
        }
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    lint {
        warningsAsErrors = true
        disable += listOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

kotlin {
    explicitApi()
    coreLibrariesVersion = libs.versions.libraryKotlin.get()
    compilerOptions {
        allWarningsAsErrors.set(true)
        languageVersion.set(KotlinVersion.KOTLIN_2_2)
        apiVersion.set(KotlinVersion.KOTLIN_2_2)
        freeCompilerArgs.add("-Xsuppress-version-warnings")
    }
}

dependencies {
    api(project(":badge-core"))

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.constraintlayout)
}

publishing {
    publications {
        register<MavenPublication>("release") {
            groupId = providers.gradleProperty("LIBRARY_GROUP").get()
            artifactId = "badge-xml"
            version = providers.environmentVariable("VERSION")
                .orElse(providers.gradleProperty("LIBRARY_VERSION"))
                .get()
            afterEvaluate {
                from(components["release"])
            }
            pom {
                name.set("Badge XML")
                description.set("A count badge view for XML layouts.")
                url.set("https://github.com/vivekkumar9798/VRShortcutBadger")
                licenses {
                    license {
                        name.set("The Apache License, Version 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }
            }
        }
    }
}

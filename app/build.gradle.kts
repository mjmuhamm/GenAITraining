plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.apollo)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kover)
}

android {
    namespace = "com.example.genaitraining"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.genaitraining"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

apollo {
    service("service") {
        packageName.set("com.example.genaitraining")
        introspection {
            endpointUrl.set("https://snowtooth.moonhighway.com/")
            schemaFile.set(file("src/main/graphql/com/example/genaitraining/schema.graphqls"))
        }
    }
}

kover {
    currentProject {
        instrumentation {
            excludedClasses.addAll(
                "com.example.genaitraining.type.*",
                "com.example.genaitraining.selections.*",
                "com.example.genaitraining.adapter.*",
                "com.example.genaitraining.*Query*",
                "com.example.genaitraining.*Mutation*",
                "com.example.genaitraining.*Subscription*",
                "*_Factory*",
                "*Provide*Factory*",
                "*_MembersInjector*",
                "*Hilt*",
                "*Dagger*",
                "*_HiltModules*",
                "*HiltModules*",
                "*_ProvideFactory*",
                "*ScreenKt*",
                "*ComposableSingletons*",
                "com.example.genaitraining.MainActivity",
                "com.example.genaitraining.GenAIApplication",
                "com.example.genaitraining.BuildConfig"
            )
        }
    }

    reports {
        filters {
            excludes {
                // Exclude Apollo generated code
                packages(
                    "com.example.genaitraining.type",
                    "com.example.genaitraining.selections",
                    "com.example.genaitraining.adapter"
                )
                classes(
                    "com.example.genaitraining.*Query*",
                    "com.example.genaitraining.*Mutation*",
                    "com.example.genaitraining.*Subscription*"
                )

                // Exclude Hilt/Dagger generated code
                packages("hilt_aggregated_deps", "dagger.hilt.internal.aggregatedroot.codegen")
                classes(
                    "*_Factory*",
                    "*Provide*Factory*",
                    "*_MembersInjector*",
                    "*Hilt*",
                    "*Dagger*",
                    "*_HiltModules*",
                    "*HiltModules*",
                    "*_ProvideFactory*",
                    "*GeneratedInjector*"
                )
                annotatedBy("*Generated*", "dagger.internal.DaggerGenerated")

                // Exclude UI Theme, Compose screens, and compiler-generated compose singletons
                packages("com.example.genaitraining.ui.theme")
                classes("*ScreenKt*", "*ComposableSingletons*")

                // Exclude Android entry points
                androidGeneratedClasses()
                classes(
                    "com.example.genaitraining.MainActivity",
                    "com.example.genaitraining.GenAIApplication",
                    "com.example.genaitraining.BuildConfig"
                )
            }
        }

        variant("debug") {
            filtersAppend {
                excludes {
                    classes(
                        "*_Factory*",
                        "*Provide*Factory*",
                        "*_MembersInjector*",
                        "*Hilt*",
                        "*Dagger*",
                        "*_HiltModules*",
                        "*HiltModules*",
                        "*_ProvideFactory*",
                        "*GeneratedInjector*",
                        "*ScreenKt*",
                        "*ComposableSingletons*",
                        "com.example.genaitraining.*Query*",
                        "com.example.genaitraining.*Mutation*",
                        "com.example.genaitraining.*Subscription*"
                    )
                    packages(
                        "com.example.genaitraining.type",
                        "com.example.genaitraining.selections",
                        "com.example.genaitraining.adapter",
                        "hilt_aggregated_deps",
                        "dagger.hilt.internal.aggregatedroot.codegen",
                        "com.example.genaitraining.ui.theme"
                    )
                }
            }
        }

        variant("release") {
            filtersAppend {
                excludes {
                    classes(
                        "*_Factory*",
                        "*Provide*Factory*",
                        "*_MembersInjector*",
                        "*Hilt*",
                        "*Dagger*",
                        "*_HiltModules*",
                        "*HiltModules*",
                        "*_ProvideFactory*",
                        "*GeneratedInjector*",
                        "*ScreenKt*",
                        "*ComposableSingletons*",
                        "com.example.genaitraining.*Query*",
                        "com.example.genaitraining.*Mutation*",
                        "com.example.genaitraining.*Subscription*"
                    )
                    packages(
                        "com.example.genaitraining.type",
                        "com.example.genaitraining.selections",
                        "com.example.genaitraining.adapter",
                        "hilt_aggregated_deps",
                        "dagger.hilt.internal.aggregatedroot.codegen",
                        "com.example.genaitraining.ui.theme"
                    )
                }
            }
        }

        total {
            verify {
                rule {
                    minBound(85)
                }
            }
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    
    implementation(libs.apollo.runtime)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.robolectric)
    testImplementation(libs.kotlinx.coroutines.test)
    
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.mockk.android)
    
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

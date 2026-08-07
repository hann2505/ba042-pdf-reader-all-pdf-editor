import com.android.build.gradle.internal.api.BaseVariantOutputImpl
import java.io.File
import java.io.FileInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Properties

fun getPropertiesFile(path: String): Properties {
    val properties = Properties()
    properties.load(FileInputStream(file(path)))
    return properties
}

fun getLocalProps(key: String): String = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) load(file.inputStream())
}[key].toString()

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.google.hiltAndroid)
    alias(libs.plugins.google.devtoolsKsp)
    alias(libs.plugins.google.services)
    alias(libs.plugins.google.firebase.crashlytics)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.navigationSafeargs)
    alias(libs.plugins.firebaseAppdistribution)
}

android {
    namespace = "com.pdf.reader.all.editor"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.pdf.reader.all.editor"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 3
        versionName = "1.0.2"

        vectorDrawables {
            useSupportLibrary = true
        }
        ndk {
            abiFilters.addAll(arrayOf("armeabi", "armeabi-v7a", "arm64-v8a", "x86", "x86_64"))
        }
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    applicationVariants.all {
        val outputFileName = rootProject.name +
                "_v${versionName}(${versionCode})" +
                "_${SimpleDateFormat("dd.MM.yyyy('('HH'h'mm')')",Locale.US).format(Date())}"+
                "_${buildType.name}"
        outputs.all {
            val output = this as? BaseVariantOutputImpl
            output?.outputFileName = "${outputFileName}.apk"
        }
        setProperty("archivesBaseName", outputFileName)
    }

    signingConfigs {
        create("release") {
            val ksFile = listOf(
                File("D:\\Key\\ba042.store"),
                File("D:/Key/ba042.store"),
                rootProject.file("key.properties"),
                rootProject.file("keystore.properties")
            ).firstOrNull { it.exists() }

            if (ksFile != null && ksFile.exists()) {
                val ksProps = Properties()
                ksFile.inputStream().use { ksProps.load(it) }
                val storePath = ksProps["storeFile"]?.toString()
                if (!storePath.isNullOrEmpty()) {
                    val storePathFile = File(storePath)
                    if (storePathFile.exists()) {
                        storeFile = storePathFile
                    }
                }
                storePassword = ksProps["storePassword"]?.toString()
                keyAlias = ksProps["keyAlias"]?.toString()
                keyPassword = ksProps["keyPassword"]?.toString()
                println("----------Alias: $keyAlias----------")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            val releaseSigning = signingConfigs.getByName("release")
            if (releaseSigning.storeFile?.exists() == true) {
                signingConfig = releaseSigning
            }
        }
        debug {
            isDebuggable = true
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }

    bundle {
        language {
            enableSplit = false
        }
    }

    buildFeatures {
        dataBinding = true
        buildConfig = true
    }
    packaging {
        resources.excludes.add("META-INF/*")
    }
    flavorDimensions += "environment"

    productFlavors {
        create("dev") {
            applicationIdSuffix = ".dev"
            resValue("string", "app_name", "PDF Reader – All PDF Viewer")
            firebaseAppDistribution {
                artifactType = "APK"
                releaseNotesFile = "./app/config/groups/ReleaseNote.txt"
                testersFile = "./app/config/groups/tester.txt"
            }
        }
        create("production")
        val testAdIds = listOf(
            "ca-app-pub-3940256099942544~3347511713", // Ad app id
            "ca-app-pub-3940256099942544/9257395921", // App Open
            "ca-app-pub-3940256099942544/6300978111", // Banner
            "ca-app-pub-3940256099942544/1033173712", // Interstitial
            "ca-app-pub-3940256099942544/8691691433", // Interstitial Video
            "ca-app-pub-3940256099942544/5224354917", // Rewarded
            "ca-app-pub-3940256099942544/5354046379", // Rewarded Interstitial
            "ca-app-pub-3940256099942544/2247696110", // Native Advanced
            "ca-app-pub-3940256099942544/1044960115"  // Native Advanced Video
        )

        fun configureFlavor(
            flavor: com.android.build.api.dsl.ApplicationProductFlavor,
            flavorName: String
        ) {
            val propertiesFile = getPropertiesFile("./config/environments/${flavorName}.properties")
            propertiesFile.forEach { (key, value) ->
                if (flavorName.equals("production", ignoreCase = true) && value in testAdIds) {
                    throw GradleException("Found test ad ID ($key : $value) in flavor 'production'. Please use a valid ad ID.")
                }
                if (flavorName.equals("dev", ignoreCase = true).not()) {
                    println("$value = $key - $flavorName")
                }
                when (key) {
                    "ad_app_id" -> {
                        flavor.manifestPlaceholders["ad_app_id"] = "$value"
                        flavor.buildConfigField("String", key.toString(), "\"$value\"")
                    }
                    "APP_NAME" -> {
                        flavor.buildConfigField("String", key.toString(), "\"$value\"")
                        flavor.resValue("string", "app_name", "\"$value\"")
                    }

                    else -> flavor.buildConfigField("String", key.toString(), "\"$value\"")
                }
            }
        }
        named("dev") {
            configureFlavor(this, "dev")
        }
        named("production") {
            configureFlavor(this, "production")
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation(libs.flexbox)
    implementation(libs.androidx.swiperefreshlayout)

    //Navigation
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    //Preference
    implementation(libs.androidx.preference.ktx)
    //Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    //lifecycle
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.lifecycle.livedata.ktx)
    //Coroutines
    implementation(libs.kotlinx.coroutines.android)
    // In-App Review
    implementation(libs.review)
    implementation(libs.review.ktx)
    //UI
    runtimeOnly(libs.androidx.recyclerview)
    implementation(libs.glide)
    ksp(libs.glide.ksp)
    implementation(libs.lottie)
    implementation(libs.androidanimations.library) { artifact { type = "aar" } }
    //GroupieAdapter
    implementation(libs.groupie)
    implementation(libs.groupie.viewbinding)
    //Dimens
    implementation(libs.sdp.android)
    //tbuomono dotIndicator
    implementation(libs.dotsindicator)
    //Timber
    implementation(libs.timber)
    //Ads
    implementation(libs.shimmer)
    implementation(libs.play.services.ads.identifier)
    implementation(libs.play.services.ads)
    //firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.config.ktx)
    implementation(libs.firebase.analytics.ktx)
    implementation(libs.firebase.messaging.ktx)
    implementation(libs.firebase.crashlytics.ktx)
    implementation(libs.google.services)
    //Api
    implementation(libs.gson)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)
    //Room
    implementation(libs.androidx.room.runtime)
    annotationProcessor(libs.androidx.room.compiler)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)

    implementation(libs.dataStore)
    implementation(libs.dataStore.preferences)

    //BK Ads Lib
    implementation(libs.core)
    implementation(libs.admob)
    implementation(libs.ads.mobile.sdk)
    implementation(project(":pdf-lib"))


/*    //Appsflyer
    implementation(libs.adrevenue)
    // https://mvnrepository.com/artifact/com.appsflyer/af-android-sdk
    implementation(libs.af.android.sdk)
    //implementation(libs.installreferrer)
    implementation(libs.homereferrer)
    implementation(libs.adrevenue)

    //Adjust
    implementation(libs.adjust.android)
    implementation (libs.installreferrer)
    // Add the following if you are using the Adjust SDK inside web views on your app
    implementation(libs.adjust.android.webbridge)
    implementation(libs.play.services.appset)*/

    //Mediation Ads
    implementation(libs.facebook)
    releaseImplementation(libs.mintegral)
    releaseImplementation(libs.pangle)
    implementation(libs.fresco)
    implementation(libs.pubscale.adapter)
    implementation(libs.premiumads.adapter)
    implementation(libs.vungle)


    //ML Kit
    implementation(libs.play.services.mlkit.document.scanner)

}
configurations.configureEach {
    exclude(group = "com.google.android.gms", module = "play-services-ads")
    exclude(group = "com.google.android.gms", module = "play-services-ads-lite")
    exclude(group = "com.pangle.global", module = "tiktok-business-android-sdk-comp")
}
tasks.register<GradleBuild>("distributionDev") {
    println("Task Distribution for Dev env")
    dependsOn("clean")
    tasks = listOf("assembleDebug", "appDistributionUploadDevDebug")
}

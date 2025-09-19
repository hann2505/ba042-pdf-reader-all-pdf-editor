pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://maven.aliyun.com/repository/jcenter") }
        maven {
            url = uri("https://maven.pkg.github.com/BKPlusResearch/BKPlus-Ads")
            credentials {
                username = "bkplus.firebase.apero@gmail.com"
                password = providers.gradleProperty("gpr.token").orNull ?: System.getenv("GPR_TOKEN")
            }
        }
        maven { url =  uri("https://jitpack.io") }
        //AppFlyer
        maven {
            url = uri("https://dl-maven-android.mintegral.com/repository/mbridge_android_sdk_oversea")
        }
        //Pangle
        maven {
            url = uri("https://artifact.bytedance.com/repository/pangle/")
        }
        //Premium Ads
        maven { url = uri("https://repo.premiumads.net/artifactory/mobile-ads-sdk/") }
    }

}

rootProject.name = "ba042-pdf-reader-all-pdf-editor"
include(":app")
include(":pdf-lib")
include(":pdf-view")
include(":pdfium")

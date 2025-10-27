plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.navigation.safeargs)
    alias(libs.plugins.dagger.hilt)

}

android {
    namespace = "com.sstechsystem.baseproject"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.sstechsystem.baseproject"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isDebuggable = true
            isJniDebuggable = true
            isMinifyEnabled = false
        }
    }

    flavorDimensions += "version"

    productFlavors {
        create("development") {
            dimension = "version"
            buildConfigField("String", "SERVER_URL", "\"https://sstechstudio.com/hfp_beta/api/user/\"")
        }

        create("staging") {
            dimension = "version"
            buildConfigField("String", "SERVER_URL", "\"https://sstechstudio.com/hfp/api/user/\"")
        }

        create("production") {
            dimension = "version"
            buildConfigField("String", "SERVER_URL", "\"https://sstechstudio.com/hfp/api/user/\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    /* Network */
    implementation(libs.squareup.okhttp)
    implementation(libs.squareup.retrofit)
    implementation(libs.squareup.retrofit.converter)
    implementation(libs.squareup.retrofit.converter.scalars)
    implementation(libs.google.gson)

    /*Navigation*/
    implementation(libs.androidx.navigation)
    implementation(libs.androidx.hilt.navigation.fragment)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.lifecycle)
    implementation(libs.javax)
    implementation(libs.google.daggerhilt)
    kapt(libs.google.daggercompiler)
}
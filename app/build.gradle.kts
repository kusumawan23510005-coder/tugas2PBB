plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.tugas2pbb"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.tugas2pbb"
        minSdk = 24
        targetSdk = 34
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

    implementation("androidx.core:core-ktx:1.13.1")

    implementation("com.google.code.gson:gson:2.10.1")

    // Appcompat: Versi 1.7.0 (Stabil)
    implementation("androidx.appcompat:appcompat:1.7.0")

    // Material Design: Versi 1.12.0
    implementation("com.google.android.material:material:1.12.0")

    // Activity: Versi 1.9.0 (PENTING: Jangan pakai 1.11.0 karena itu butuh API 36)
    implementation("androidx.activity:activity:1.9.0")

    // Layout
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // --- RETROFIT (Untuk Konek Laravel) ---
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.9.0")

    // --- TESTING (Bawaan) ---
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")


}
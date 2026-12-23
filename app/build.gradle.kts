plugins {
 id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose"); id("org.jetbrains.kotlin.kapt"); id("com.google.dagger.hilt.android")
}
android {
 namespace = "rahuldharmkar.simpleEnergy"
 compileSdk = 35
 defaultConfig { applicationId = "rahuldharmkar.simpleEnergy"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "1.0" }
 buildFeatures { compose = true }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
kapt { correctErrorTypes = true }
dependencies {
 implementation(platform("androidx.compose:compose-bom:2025.01.00"))
 implementation("androidx.compose.material3:material3")
 implementation("androidx.activity:activity-compose:1.10.0")
 implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
 implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
 implementation("androidx.navigation:navigation-compose:2.8.5")
 implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
 implementation("com.google.dagger:hilt-android:2.53.1")
 kapt("com.google.dagger:hilt-compiler:2.53.1")
 implementation("com.squareup.retrofit2:retrofit:2.11.0")
 implementation("com.squareup.retrofit2:converter-gson:2.11.0")
 implementation("com.squareup.okhttp3:okhttp:4.12.0")
 implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
 testImplementation("junit:junit:4.13.2")
 testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
 testImplementation("app.cash.turbine:turbine:1.2.0")
}

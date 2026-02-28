plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("com.google.devtools.ksp")
    id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin")
}

android {
    namespace = "com.example.estacion_residuos"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.estacion_residuos"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "1.1.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField ("String", "BASE_URL_EMAIL_SERVICE", "\"\"")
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
    buildFeatures{
        viewBinding = true
        buildConfig = true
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
    implementation(libs.play.services.mlkit.barcode.scanning)
    implementation(libs.androidx.legacy.support.v4)
    //Fragment
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.media3.test.utils)
    implementation(libs.androidx.material3)
    implementation(libs.play.services.location)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    //Camera
    implementation(libs.bundles.camerax)
    //Room
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)
    implementation("androidx.sqlite:sqlite:2.4.0")
    implementation("androidx.sqlite:sqlite-framework:2.4.0")
    //Coroutines
    implementation(libs.kotlinx.coroutines.android)
    //ViewModel con soporte KTX
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    //Retrofit
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.gson)
    implementation(libs.gson)
    //Interceptor
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    //Card
    implementation("androidx.cardview:cardview:1.0.0")
    //Material
    implementation("com.google.android.material:material:1.13.0")

    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")
    //Gestor de imagenes
    implementation("com.github.bumptech.glide:glide:4.13.0")
    //Navegacion
    val navVersion = "2.7.1"
    implementation ("androidx.navigation:navigation-fragment-ktx:$navVersion")
    implementation ("androidx.navigation:navigation-ui-ktx:$navVersion")
    //  ML Kit
    implementation("com.google.android.datatransport:transport-runtime:2.2.6")
    // openstreetmap
    implementation("org.osmdroid:osmdroid-android:6.1.18")
    implementation("com.github.MKergall:osmbonuspack:6.9.0")
    implementation("com.getkeepsafe.taptargetview:taptargetview:1.13.3")
}

secrets {
    propertiesFileName = "secrets.properties"
    ignoreList.add("sdk.*")
}
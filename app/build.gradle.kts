plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.kti_pms"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.kti_pms"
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
    }

    packagingOptions {
        // mencegah bentrok META-INF dari UCrop, Glide, dan beberapa library
        resources.excludes.add("META-INF/*")
    }
}

dependencies {

    // ===========================
    //       FIREBASE
    // ===========================
    implementation(platform("com.google.firebase:firebase-bom:33.1.2"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-storage")

    // ===========================
    //       ANDROIDX
    // ===========================
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.core:core:1.12.0")   // tambahan untuk FileProvider
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.10.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Navigation
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.5")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.5")

    // ===========================
    //           ROOM
    // ===========================
    implementation("androidx.room:room-runtime:2.5.2")
    annotationProcessor("androidx.room:room-compiler:2.5.2")
    implementation("androidx.room:room-ktx:2.5.2")

    // ===========================
    //        QR SCANNER
    // ===========================
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // ===========================
    //   IMAGE LOADER (GLIDE)
    // ===========================
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    // ===========================
    //     CIRCLE IMAGE VIEW
    // ===========================
    implementation("de.hdodenhof:circleimageview:3.1.0") // foto profil bulat

    // ===========================
    //     UCROP (CROP FOTO)
    // ===========================
    implementation("com.github.yalantis:ucrop:2.2.8")

    // ===========================
    //  PHOTOVIEW (ZOOM IMAGE)
    // ===========================
    implementation("com.github.chrisbanes:PhotoView:2.3.0")

    // ===========================
    //        SWIPE REFRESH
    // ===========================
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

    // ===========================
    //         TESTING
    // ===========================
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}

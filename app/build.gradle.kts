plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("androidx.navigation.safeargs.kotlin")
    id("kotlin-kapt")
    id("com.google.gms.google-services")
 }


android {
    namespace = "com.example.compot"
    compileSdk = 34 // Снижаем до 34 для большей стабильности с текущими библиотеками

    defaultConfig {
        applicationId = "com.example.compot"
        minSdk = 25
        targetSdk = 34 // Снижаем до 34
        versionCode = 1
        versionName = "1.0"
        multiDexEnabled = true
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
    // Указываем версию компилятора Compose для стабильности
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }
    // Включаем packagingOptions для решения возможных конфликтов
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "META-INF/native-image/reflect-config.json"
            excludes += "META-INF/native-image/resource-config.json"
        }
    }
}

dependencies {
    // --- ПЛАТФОРМА COMPOSE (BOM) ---
     val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    // --- ЯДРО И ЖИЗНЕННЫЙ ЦИКЛ ---
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.3")

    // --- ИНТЕРФЕЙС COMPOSE ---
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // --- НАВИГАЦИЯ COMPOSE ---
    // Используем ТОЛЬКО compose-навигацию
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // --- БАЗА ДАННЫХ (ROOM) ---
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1") // Важно: ksp, а не kapt

    // --- КОРОТИНЫ ---
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")

    // --- ЗАГРУЗКА ИЗОБРАЖЕНИЙ (COIL) ---
    implementation("io.coil-kt:coil-compose:2.6.0")

    // --- ЧТЕНИЕ PDF ---
     implementation("com.github.mhiew:android-pdf-viewer:3.2.0-beta.1")

    //Извлечение текста из PDF
    implementation("com.itextpdf:kernel:8.0.4")
    implementation("com.itextpdf:io:8.0.4")
    implementation("com.itextpdf:layout:8.0.4")

    // --- FIREBASE ---
    implementation(platform("com.google.firebase:firebase-bom:33.1.1"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-database")

    // --- ИНСТРУМЕНТЫ ДЛЯ ОТЛАДКИ ---
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    // --- ТЕСТИРОВАНИЕ ---
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
}

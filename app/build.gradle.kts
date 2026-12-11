plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)               // 이 모듈에 KSP 적용
}

android {
    namespace = "com.example.questionproject"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.questionproject"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false          // 코드 축소, 난독화(R8) 끄기: 이 에러의 원인이 되는 단계를 건너뛴다
            isShrinkResources = false        // 리소스 축소도 끈다 (minify가 꺼지면 같이 꺼야 한다)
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
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation("androidx.room3:room3-runtime:3.0.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.0") // Compose에서 viewModel()을 쓰게 해주는 라이브러리
    implementation("androidx.sqlite:sqlite-bundled:2.7.1") // Room이 DB를 열 때 쓰는 SQLite 엔진 (앱에 포함되어 배포됨)
    ksp("androidx.room3:room3-compiler:3.0.3") // @Entity, @Dao, @Database를 읽고 AppDatabase_Impl을 생성
    implementation("androidx.compose.material:material-icons-core") // Icons.Default.Edit, Delete, Add 같은 기본 아이콘 모음
}
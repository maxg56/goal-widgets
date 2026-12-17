plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.play.publisher)
}

android {
    namespace = "app.goalwidgets"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.goalwidgets"
        minSdk = 26 // Android 8.0
        targetSdk = 36
        // Surchargés par la CI : android-play.yml (-PversionCode=<numéro du build Play>,
        // -PversionName=<tag vX.Y.Z sans le v>) et android-preview.yml. En local : 1 / 0.1.0.
        versionCode = providers.gradleProperty("versionCode").orNull?.toInt() ?: 1
        versionName = providers.gradleProperty("versionName").orNull ?: "0.1.0"
    }
    androidResources {
        // Anglais (values/, langue par défaut) et français (values-fr/) : les traductions des
        // bibliothèques (Material, Compose…) dans d'autres langues ne feraient que grossir l'app.
        // Ajouter ici toute nouvelle langue (values-xx/), ainsi que dans res/xml/locales_config.xml.
        localeFilters += listOf("en", "fr")
    }

    // Signature de la release : la CLÉ D'ENVOI du Play Store (upload key, cf. docs/play-store.md),
    // fournie par la CI (.github/workflows/android-play.yml) via ces variables d'environnement.
    // Google re-signe ensuite l'app avec la clé de l'app (Play App Signing). Sans ces variables
    // (build local), la release reste non signée. Aucun fichier de clé dans le dépôt.
    val releaseKeystore = providers.environmentVariable("SIGNING_KEYSTORE_PATH").orNull
    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = file(releaseKeystore)
                storePassword = providers.environmentVariable("SIGNING_STORE_PASSWORD").orNull
                keyAlias = providers.environmentVariable("SIGNING_KEY_ALIAS").orNull
                keyPassword = providers.environmentVariable("SIGNING_KEY_PASSWORD").orNull
            }
        }
    }

    buildTypes {
        release {
            // R8 : code et ressources inutilisés retirés, APK bien plus léger (règles : proguard-rules.pro).
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (releaseKeystore != null) signingConfig = signingConfigs.getByName("release")
        }
        // Build de test d'une branche (.github/workflows/android-preview.yml) : identique à la release
        // (minifiée) mais installée À CÔTÉ de l'app (autre applicationId, autre nom).
        create("preview") {
            initWith(getByName("release"))
            applicationIdSuffix = ".preview"
            versionNameSuffix = "-preview"
            matchingFallbacks += listOf("release")
            signingConfig = signingConfigs.getByName(if (releaseKeystore != null) "release" else "debug")
        }
    }
    bundle {
        // Langue choisie dans l'app (Android 13+, locales_config) : toutes les langues dans le
        // module de base, sinon une langue différente de celle du système pourrait manquer.
        language { enableSplit = false }
    }
    // Les builds « preview » (autre applicationId) ne vont jamais sur le Play Store.
    playConfigs { register("preview") { enabled.set(false) } }
    sourceSets {
        // Même code « sans debug » que la release (NotificationDebugSection vide).
        getByName("preview") { java.srcDir("src/release/kotlin") }
    }
    packaging {
        resources {
            // Fichiers de build des bibliothèques, jamais lus à l'exécution.
            excludes += listOf("DebugProbesKt.bin", "META-INF/*.version", "META-INF/androidx.*", "META-INF/com.google.*")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        // BuildConfig.DEBUG : section « Debug » des notifications (t14).
        buildConfig = true
    }
    testOptions {
        unitTests.all { it.useJUnitPlatform() }
        // Captures des widgets (WidgetScreenshots, Robolectric) : ressources Android des bibliothèques.
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

// Envoi sur le Play Store (Gradle Play Publisher) : `./gradlew publishReleaseBundle` envoie l'AAB,
// les notes de version et la fiche (textes et images de src/main/play/) — cf. docs/play-store.md.
// Lancé par .github/workflows/android-play.yml ; la clé du compte de service n'est jamais commitée.
play {
    providers.environmentVariable("PLAY_SERVICE_ACCOUNT_JSON_PATH").orNull?.let {
        serviceAccountCredentials.set(file(it))
    }
    defaultToAppBundles.set(true)
    // -PplayTrack=internal|alpha|beta|production (internal par défaut).
    track.set(providers.gradleProperty("playTrack").orElse("internal"))
    // -PplayStatus=draft|completed : « draft » tant que l'app n'a jamais été publiée (exigé par Google).
    releaseStatus.set(
        when (providers.gradleProperty("playStatus").orNull) {
            "completed" -> com.github.triplet.gradle.androidpublisher.ReleaseStatus.COMPLETED
            else -> com.github.triplet.gradle.androidpublisher.ReleaseStatus.DRAFT
        },
    )
}

ksp {
    // Schémas Room versionnés (app/schemas) : base des futures migrations.
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(project(":core"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.work.runtime.ktx)
    // Mises à jour et avis dans l'app, via l'application Google Play (aucune permission réseau).
    implementation(libs.play.app.update.ktx)
    implementation(libs.play.review.ktx)
    implementation(libs.androidx.fragment)

    // Tests JVM de la migration Room (SQLite réel via JDBC, sans appareil ni Robolectric).
    testImplementation(platform("org.junit:junit-bom:5.11.3"))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
    testImplementation(libs.sqlite.jdbc)
    testImplementation(libs.kotlinx.serialization.json)
    // Captures des widgets en JVM (Robolectric, rendu natif) : JUnit 4 via le moteur « vintage ».
    testImplementation(libs.robolectric)
    testImplementation(libs.junit4)
    testRuntimeOnly(libs.junit.vintage.engine)
}

tasks.withType<Test>().configureEach {
    // -Pscreenshots : WidgetScreenshots écrit les PNG dans build/widget-screenshots (sinon ignoré).
    systemProperty("widgetScreenshotsDir", layout.buildDirectory.dir("widget-screenshots").get().asFile.absolutePath)
    if (providers.gradleProperty("screenshots").isPresent) {
        systemProperty("widgetScreenshots", "true")
    } else {
        // Robolectric démarre un bac à sable lourd : hors -Pscreenshots, la classe n'est pas lancée.
        filter.excludeTestsMatching("*WidgetScreenshots*")
    }
    // Schémas Room exportés (app/schemas) lus par Migration1To2Test.
    val schemas = layout.projectDirectory.dir("schemas")
    inputs.dir(schemas).withPropertyName("roomSchemas")
    systemProperty("roomSchemasDir", schemas.asFile.absolutePath)
}

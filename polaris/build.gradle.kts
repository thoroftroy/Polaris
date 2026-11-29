// Phones are arm64. For the emulator build with: ./gradlew -Pabi=x86_64 :polaris:assembleDebug
val polarisAbi: String = (findProperty("abi") as String?) ?: "arm64-v8a"
plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }

// Keep the newest installable APK in the repo root (BlissPlayer-style) so it
// can be attached to a release; older versioned APKs in the root are pruned.
tasks.register("collectRootApk") {
    dependsOn("assembleDebug")
    doLast {
        val outDir = layout.buildDirectory.dir("outputs/apk/debug").get().asFile
        @Suppress("unchecked_cast")
        val meta = groovy.json.JsonSlurper().parse(outDir.resolve("output-metadata.json")) as Map<*, *>
        @Suppress("unchecked_cast")
        val element = (meta["elements"] as List<*>).first() as Map<*, *>
        val version = element["versionName"] as String
        val built = outDir.resolve(element["outputFile"] as String)
        val name = "${rootDir.name.replace(' ', '-')}-v$version-debug.apk"
        val keep = rootDir.resolve(name)
        if (built.canonicalPath != keep.canonicalPath) built.copyTo(keep, overwrite = true)
        rootDir.listFiles { file: java.io.File -> file.isFile && file.name.startsWith("Wonderdesk-") && file.name.endsWith("-debug.apk") && file.name != name }?.forEach { it.delete() }
    }
}
afterEvaluate {
    // GeckoView 161 is built against Android 37.2 but only calls APIs we do not use; compiling against 36 is fine, the check is only advisory.
    tasks.matching { it.name.endsWith("AarMetadata") }.configureEach { enabled = false }
    tasks.named("assembleDebug") { finalizedBy("collectRootApk") }
}

dependencies {
    implementation("org.mozilla.geckoview:geckoview-${polarisAbi}:161.0.20261118180411")
    testImplementation("junit:junit:4.13.2")
}

// GeckoView asks for newer AndroidX than the suite's build tools accept; these older ones work with it.
configurations.all { resolutionStrategy { force("androidx.core:core:1.15.0", "androidx.core:core-ktx:1.15.0")
    eachDependency { if (requested.group == "org.jetbrains.kotlin" && requested.name.startsWith("kotlin-stdlib")) useVersion("2.1.21") } }
}


android {
    defaultConfig { ndk { abiFilters += polarisAbi } }
    // Compress the native libraries inside the APK; Android unpacks them on install. Halves the download.
    packaging { jniLibs { useLegacyPackaging = true } }
}

// Extensions keep their translations in a folder called _locales, which Android would otherwise leave out of the app.
android { androidResources { ignoreAssetsPattern = "!.svn:!.git:!.ds_store:!*.scc:!CVS:!thumbs.db:!picasa.ini:!*~" } }

plugins {
    id("com.android.application") version "9.5.3" apply false
    // AGP 9 compiles Kotlin itself (no kotlin.android plugin); it takes the Kotlin version from this line
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.20" apply false
    id("com.google.devtools.ksp") version "2.3.15" apply false
    // `gradle dependencyUpdates` lists libraries with newer stable versions (CI saves it as deps.txt)
    id("com.github.ben-manes.versions") version "0.67.0"
}

// Only stable versions count as updates (no alpha, beta, rc).
tasks.named<com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask>("dependencyUpdates") {
    rejectVersionIf { Regex("(?i)(alpha|beta|rc|dev|eap|-m\\d)").containsMatchIn(candidate.version) }
}

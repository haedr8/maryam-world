plugins {
    id("com.android.application") version "8.10.1" apply false
    id("org.jetbrains.kotlin.android") version "2.4.20" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.20" apply false
    id("com.google.devtools.ksp") version "2.3.15" apply false
    // `gradle dependencyUpdates` lists libraries with newer stable versions (CI saves it as deps.txt)
    id("com.github.ben-manes.versions") version "0.53.0"
}

// Only stable versions count as updates (no alpha, beta, rc).
tasks.named<com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask>("dependencyUpdates") {
    rejectVersionIf { Regex("(?i)(alpha|beta|rc|dev|eap|-m\\d)").containsMatchIn(candidate.version) }
}

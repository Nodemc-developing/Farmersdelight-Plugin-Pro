import java.nio.file.Files
import java.security.MessageDigest
import java.util.HexFormat
import java.util.TreeMap
import java.util.zip.ZipFile
import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("java")
    // Use the Shadow release that supports Gradle 9 and relocates the generated Java classes.
    id("com.gradleup.shadow") version "9.4.3"
}

group = "com.huidu.farmersdelight"
version = "1.2.12"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    mavenLocal()
    maven("https://repo.momirealms.net/releases/")
    maven("https://repo.momirealms.net/snapshots/") {
        content { includeGroup("net.momirealms") }
    }
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
}

// Compile the distribution on the oldest supported API. CI varies only the host used by tests.
val ceVersion = providers.gradleProperty("ceVersion").getOrElse("26.9")
val ceTestVersion = providers.gradleProperty("ceTestVersion").getOrElse(ceVersion)
val ceJar = providers.gradleProperty("ceJar").orElse(providers.environmentVariable("FARMERSDELIGHT_CE_JAR"))
val fluidCoreJar = providers.gradleProperty("fluidCoreJar").orElse(
    layout.projectDirectory.file("libs/FluidCore-0.1.0-SNAPSHOT.jar").asFile.absolutePath)
val ceLibraries = providers.gradleProperty("ceLibraries")
val ceSnapshotProxy = layout.buildDirectory.file("ceSnapshot/craft-engine-proxy.jar")
val ceSnapshotPlugin = layout.buildDirectory.file("ceSnapshot/craft-engine.jar")
val ceSnapshotLibraryDirectory = layout.buildDirectory.dir("ceSnapshot/libraries")
val extractCraftEngineProxy = tasks.register("extractCraftEngineProxy") {
    onlyIf { ceJar.isPresent }
    if (ceJar.isPresent) inputs.file(ceJar.get())
    if (ceLibraries.isPresent) inputs.files(fileTree(ceLibraries.get()) { include("**/*-remapped.jar") })
    outputs.file(ceSnapshotProxy)
    outputs.file(ceSnapshotPlugin)
    outputs.dir(ceSnapshotLibraryDirectory)
    doLast {
        val target = ceSnapshotProxy.get().asFile
        target.parentFile.mkdirs()
        file(ceJar.get()).copyTo(ceSnapshotPlugin.get().asFile, overwrite = true)
        if (ceLibraries.isPresent) copy {
            from(fileTree(ceLibraries.get()) { include("**/*-remapped.jar") })
            into(ceSnapshotLibraryDirectory)
        }
        ZipFile(file(ceJar.get())).use { jar ->
            val entry = jar.getEntry("proxy.jarinjar")
                ?: throw GradleException("CraftEngine snapshot is missing proxy.jarinjar")
            jar.getInputStream(entry).use { input -> target.outputStream().use { input.copyTo(it) } }
        }
    }
}
val ceSnapshotFiles = files(ceSnapshotProxy).builtBy(extractCraftEngineProxy)
val ceSnapshotPluginFiles = files(ceSnapshotPlugin).builtBy(extractCraftEngineProxy)
val ceSnapshotLibraryFiles = files(fileTree(ceSnapshotLibraryDirectory) { include("**/*.jar") }).builtBy(extractCraftEngineProxy)
// CraftEngine remaps these public libraries at startup. Build the same API namespace for
// compilation and tests when a local remapped-library directory is not supplied.
val ceCompileApiLibraries = configurations.create("ceCompileApiLibraries") { isTransitive = false }
val prepareCeCompileApi = tasks.register<ShadowJar>("prepareCeCompileApi") {
    archiveFileName.set("ce-compile-api.jar")
    destinationDirectory.set(layout.buildDirectory.dir("ceSnapshot/compile-api"))
    configurations = listOf(ceCompileApiLibraries)
    relocate("org.snakeyaml.engine", "net.momirealms.craftengine.libraries.snakeyaml.engine")
    // Only the CE type signatures are needed. Do not install Jimfs as a JVM-wide provider.
    exclude("META-INF/services/java.nio.file.spi.FileSystemProvider")
    relocate("com.google.common.jimfs", "net.momirealms.craftengine.libraries.jimfs")
    relocate("net.momirealms.sparrow.nbt", "net.momirealms.craftengine.libraries.nbt")
    relocate("com.github.benmanes.caffeine", "net.momirealms.craftengine.libraries.caffeine")
    relocate("net.kyori.adventure", "net.momirealms.craftengine.libraries.adventure")
}
val ceCompileApiFiles = files(prepareCeCompileApi.flatMap { it.archiveFile }).builtBy(prepareCeCompileApi)

dependencies {
    add(ceCompileApiLibraries.name, "org.snakeyaml:snakeyaml-engine:3.1.1")
    add(ceCompileApiLibraries.name, "com.google.jimfs:jimfs:1.3.2")
    add(ceCompileApiLibraries.name, "net.momirealms:sparrow-util:0.137")
    add(ceCompileApiLibraries.name, "net.momirealms:sparrow-nbt:0.25")
    add(ceCompileApiLibraries.name, "com.github.ben-manes.caffeine:caffeine:3.3.0")
    add(ceCompileApiLibraries.name, "net.kyori:adventure-api:5.2.0")
    add(ceCompileApiLibraries.name, "net.kyori:adventure-key:5.2.0")
    if (!ceLibraries.isPresent) {
        compileOnly(ceCompileApiFiles)
        testImplementation(ceCompileApiFiles)
    }
    // Compile shared gameplay against the oldest supported server API.
    compileOnly("io.papermc.paper:paper-api:1.21-R0.1-SNAPSHOT")
    compileOnly("org.jetbrains:annotations:26.1.0")
    // Already provided by Paper; only the transport API is needed for per-player display packets.
    compileOnly("io.netty:netty-transport:4.1.135.Final")

    // CraftEngine from the official Maven repository.
    if (ceJar.isPresent) {
        // Allows compatibility checks against unpublished snapshots without bundling the server plugin.
        compileOnly(ceSnapshotPluginFiles)
        compileOnly(ceSnapshotFiles)
        if (ceLibraries.isPresent) {
            compileOnly(ceSnapshotLibraryFiles)
        }
    } else {
        compileOnly("net.momirealms:craft-engine-bukkit:$ceVersion")
        compileOnly("net.momirealms:craft-engine-core:$ceVersion")
        // CE ships the proxy classes in a separate artifact.
        compileOnly("net.momirealms:craft-engine-bukkit-proxy:$ceVersion")
    }

    compileOnly("me.clip:placeholderapi:2.11.6")
    // AntiGriefLib: unified protection facade over 24+ land/claim plugins (MIT). Bundled and relocated:
    // Bukkit plugin classloaders are NOT isolated for legacy plugin.yml plugins (PluginClassLoader falls
    // back to the other plugins' loaders), so an un-relocated copy is shared server-wide and whichever
    // plugin loads first decides the version everyone gets. isTransitive=false skips its compile-only
    // annotations. Its per-plugin providers load only when the matching land plugin is present.
    implementation("net.momirealms:antigrieflib:1.0.11") { isTransitive = false }
    // bStats metrics (Maven Central). Relocated for the same reason, which is also what bStats itself
    // requires of every plugin that bundles it.
    implementation("org.bstats:bstats-bukkit:3.2.1")
    // Paper and Folia ship org.xerial:sqlite-jdbc in the server runtime classpath.
    compileOnly("org.xerial:sqlite-jdbc:3.53.4.0") { isTransitive = false }
    testImplementation("org.xerial:sqlite-jdbc:3.53.4.0") { isTransitive = false }
    implementation("net.momirealms:sparrow-yaml:1.0.22")
    implementation("net.momirealms:sparrow-ui:beta.38") { isTransitive = false }
    // UltimateAdvancementAPI: separate server plugin; vendored only for offline compile against its API.
    compileOnly(files("libs/UltimateAdvancementAPI-Plugin-2.8.1-pro.3.jar"))
    // FluidCore remains a separate optional plugin and owns these runtime types.
    compileOnly(files(fluidCoreJar.get()))
    testImplementation(files(fluidCoreJar.get()))
    // Unit fixtures exercise modern metadata; production compilation still uses the 1.21 API above.
    testImplementation("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
    if (ceJar.isPresent) {
        testImplementation(ceSnapshotPluginFiles)
        testImplementation(ceSnapshotFiles)
        if (ceLibraries.isPresent) {
            testImplementation(ceSnapshotLibraryFiles)
        }
    } else {
        testImplementation("net.momirealms:craft-engine-bukkit:$ceTestVersion")
        testImplementation("net.momirealms:craft-engine-core:$ceTestVersion")
        testImplementation("net.momirealms:craft-engine-bukkit-proxy:$ceTestVersion")
    }
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("io.netty:netty-transport:4.1.135.Final")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

configurations.all {
    resolutionStrategy {
        // Force patched transitive dependency versions for compilation only; they are not bundled.
        force("org.codehaus.plexus:plexus-utils:4.0.3")
        force("org.apache.commons:commons-lang3:3.18.0")
    }
}

val debugToolsBuild = providers.gradleProperty("debugTools")
    .map { it.equals("true", ignoreCase = true) }
    // Debug tools require -PdebugTools=true. Runtime statistics are available through /fd stats.
    .orElse(false)
val pluginArchiveBaseName = "Farmersdelight-Plugin-Pro"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
    options.compilerArgs.add("-Xlint:deprecation")
}

// Older CE releases reject Minecraft 26.4.1 during VersionHelper initialization.
val testMinecraft = if (ceTestVersion.matches(Regex("""26\.12(?:[.+-].*)?"""))) "26.4.1" else "26.3"
sourceSets.test { resources.srcDir("src/test/hosts/$testMinecraft") }

tasks.test {
    systemProperty("fd.testMinecraft", testMinecraft)
    useJUnitPlatform()
    defaultCharacterEncoding = "UTF-8"
    dependsOn("shadowJar", "apiJar", "contentPackZip")
    inputs.file(tasks.named<Zip>("contentPackZip").flatMap { it.archiveFile }).withPropertyName("contentPack")
    inputs.file(tasks.shadowJar.flatMap { it.archiveFile }).withPropertyName("pluginJar")
    doFirst {
        systemProperty("java.io.tmpdir", temporaryDir.absolutePath)
        systemProperty("fd.contentPack", tasks.named<Zip>("contentPackZip").get().archiveFile.get().asFile.absolutePath)
        systemProperty("fd.pluginJar", tasks.shadowJar.get().archiveFile.get().asFile.absolutePath)
        systemProperty("fd.apiJar", tasks.named<Jar>("apiJar").get().archiveFile.get().asFile.absolutePath)
    }
    // ApiDocsDriftTest reads the api pages from the wiki repository (checked out beside this repository's
    // parent locally, under wiki/ in CI). Declaring them as inputs keeps the task from staying "up to date"
    // when only a page changed, which is exactly the drift the test exists to catch. Only a checkout that
    // is actually present can be declared: a directory input has to exist.
    listOf(
        file("api-docs"),
        file("wiki/api-docs"),
        file("../../FarmersdelightPluginWiKi/api-docs"),
    ).filter { it.isDirectory }.forEach { docs ->
        inputs.dir(docs).withPropertyName("apiDocs:${docs.name}")
    }
    doLast {
        // Incomplete JUnit reports must not turn a test-listener failure into a successful build.
        val skipped = Regex("(?m)^\\s*<skipped(?:\\s|/|>)")
        val reportsWithSkips = reports.junitXml.outputLocation.get().asFile.walkTopDown()
            .filter { it.isFile && it.name.startsWith("TEST-") && it.extension == "xml" }
            .filter { skipped.containsMatchIn(it.readText()) }.toList()
        check(reportsWithSkips.isEmpty()) {
            "Tests were skipped or not fully reported: ${reportsWithSkips.joinToString { it.name }}"
        }
    }
}

val generateBundledContentHashes = tasks.register("generateBundledContentHashes") {
    group = "build"
    description = "Precomputes SHA-256 hashes for craftengine/ assets so the plugin JAR does not need to bundle them."
    val sourceDir = layout.projectDirectory.dir("src/main/resources/craftengine")
    val outputDir = layout.buildDirectory.dir("generated/resources/bundledContent")
    inputs.dir(sourceDir).withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.dir(outputDir)
    doLast {
        val root = sourceDir.asFile.toPath()
        val hashes = TreeMap<String, String>()
        if (Files.isDirectory(root)) {
            Files.walk(root).use { stream ->
                stream.filter { Files.isRegularFile(it) }.forEach { path ->
                    val rel = "craftengine/" + root.relativize(path).toString().replace('\\', '/')
                    val digest = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(path))
                    hashes[rel] = HexFormat.of().formatHex(digest)
                }
            }
        }
        val target = outputDir.get().file("content/bundled-current.json").asFile
        target.parentFile.mkdirs()
        val body = buildString {
            append("{\n")
            val entries = hashes.entries.toList()
            entries.forEachIndexed { index, (key, value) ->
                val escapedKey = key.replace("\\", "\\\\").replace("\"", "\\\"")
                append("  \"").append(escapedKey).append("\": \"").append(value).append("\"")
                if (index + 1 < entries.size) append(",")
                append("\n")
            }
            append("}\n")
        }
        target.writeText(body, Charsets.UTF_8)
    }
}

tasks.processResources {
    dependsOn(generateBundledContentHashes)
    from(generateBundledContentHashes)
    filteringCharset = "UTF-8"
    val pluginVersion = project.version.toString()
    inputs.property("pluginVersion", pluginVersion)
    filesMatching("paper-plugin.yml") {
        expand("version" to pluginVersion)
    }
}

sourceSets {
    named("main") {
        java.srcDir(layout.buildDirectory.dir("generated/sources/buildFlags"))
        if (debugToolsBuild.get()) {
            java.srcDir("src/debugTools/java")
        }
    }
}

val writeBuildFlags = tasks.register("writeBuildFlags") {
    val outputDir = layout.buildDirectory.dir("generated/sources/buildFlags/com/huidu/farmersdelight")
    inputs.property("debugTools", debugToolsBuild)
    outputs.dir(outputDir)
    doLast {
        val file = outputDir.get().file("BuildFlags.java").asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            package com.huidu.farmersdelight;

            public final class BuildFlags {

                public static final boolean DEBUG_TOOLS = ${debugToolsBuild.get()};

                private BuildFlags() {
                }
            }
            """.trimIndent(),
            Charsets.UTF_8
        )
    }
}

tasks.compileJava {
    dependsOn(writeBuildFlags)
    doFirst {
        if (!debugToolsBuild.get()) {
            delete(layout.buildDirectory.dir("classes/java/main/com/huidu/farmersdelight/debug"))
        }
    }
}

tasks.shadowJar {
    archiveBaseName.set(pluginArchiveBaseName)
    // Only the debug build, which never leaves the development machine, carries a classifier.
    archiveClassifier.set(if (debugToolsBuild.get()) "debug" else "")
    if (!debugToolsBuild.get()) {
        exclude("com/huidu/farmersdelight/debug/**")
    }
    // Content packs ship in the standalone -content-pack.zip; ownership uses content/bundled-current.json.
    exclude("craftengine/**")
    manifest {
        attributes(
            "Implementation-Title" to "Farmersdelight-Plugin-Pro",
            "Implementation-Version" to project.version
        )
    }
    relocate("org.bstats", "com.huidu.farmersdelight.libs.bstats")
    relocate("net.momirealms.antigrieflib", "com.huidu.farmersdelight.libs.antigrieflib")
    relocate("net.momirealms.sparrow.yaml", "com.huidu.farmersdelight.libs.sparrow.yaml")
    relocate("net.momirealms.sparrow.ui", "com.huidu.farmersdelight.libs.sparrow.ui")
    from("LICENSE") {
        into("META-INF/licenses")
        rename { "Farmersdelight-Plugin-Pro-AGPL-3.0.txt" }
    }
}

tasks.jar {
    enabled = false
}

// api-only jar: just com.huidu.farmersdelight.api.** — for addons to compile against (compileOnly) without
// exposing internal packages. Addons reference only api.**, so this is all they need; the real
// FD plugin provides the implementation at runtime. Output: build/libs/<base>-<version>-api.jar.
tasks.register<Jar>("apiJar") {
    group = "build"
    description = "Builds an api-only jar (com.huidu.farmersdelight.api.**) for addon development."
    dependsOn(tasks.classes)
    archiveClassifier.set("api")
    from(sourceSets.main.get().output) {
        include("com/huidu/farmersdelight/api/**")
    }
    from("LICENSE") {
        into("META-INF/licenses")
        rename { "Farmersdelight-Plugin-Pro-AGPL-3.0.txt" }
    }
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

// Content is installed by the operator; startup/reload never unpack these files.
val contentPackZip = tasks.register<Zip>("contentPackZip") {
    group = "build"
    description = "Builds the manually installed CraftEngine content packs."
    archiveBaseName.set(pluginArchiveBaseName)
    archiveClassifier.set("content-pack")
    destinationDirectory.set(layout.buildDirectory.dir("libs"))
    duplicatesStrategy = DuplicatesStrategy.FAIL
    from("src/main/resources/craftengine")
    from("LICENSE") { into("farmersdelight"); rename { "PLUGIN-LICENSE-AGPL-3.0.txt" } }
    from("src/main/resources/NOTICE.txt") { into("farmersdelight") }
    from("src/main/resources/recipes") {
        include("cooking_pot_recipes.yml", "cutting_board_recipes.yml", "food_groups.yml", "special_recipes.yml")
        into("farmersdelight/configuration/recipes")
    }
}
tasks.build { dependsOn(contentPackZip) }

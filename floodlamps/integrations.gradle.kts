// Compile against the Java 17 generic peripheral API shared by all targets. No mapped game types cross it.
repositories {
    exclusiveContent {
        forRepository {
            maven("https://api.modrinth.com/maven") { name = "Modrinth" }
        }
        filter { includeModule("maven.modrinth", "cc-tweaked") }
    }
}
dependencies {
    add("compileOnly", "maven.modrinth:cc-tweaked:Qm9iIIEY") { isTransitive = false }
}

// Only the client needs the renderer. Keep the API out of the shipped jar.
val luminelVersion = parent!!.property("luminel_api_version").toString()
// This local preview compiles the isolated stencil adapter against a matching 1.6 API jar.
val maskApi = providers.gradleProperty("floodlamps.maskApi").orNull
dependencies {
    if (maskApi != null) {
        add("compileOnly", files(rootProject.file(maskApi)))
    } else {
        add("compileOnly", "dev.luminel:luminel-api:1.6.0")
    }
    add("testImplementation", "dev.luminel:luminel-api-testkit:$luminelVersion")
}

// Pass absolute local jar paths only to the node being launched. Older loaders remap them for development.
val runtimeConfiguration = extra["integrationRuntime"].toString()
val runModsHere = gradle.startParameter.taskNames.any { it.startsWith("${project.path}:") }
val runMods = findProperty("floodlamps.runMods")?.toString().orEmpty().split(",").map { it.trim() }
    .filter { it.isNotEmpty() && runModsHere }
val localMods = runMods.map { file(it) }
if (localMods.isNotEmpty()) {
    repositories {
        exclusiveContent {
            forRepository {
                flatDir {
                    name = "Local mods"
                    dirs(localMods.map { it.parentFile })
                }
            }
            filter { includeGroup("floodlamps.local") }
        }
    }
}
// A local jar's version: the first 16 hex digits of the SHA-256 of what it holds. Loom keeps a mod's remap by its name
// and version, so a jar built again under the same file name, versioned alike, ran the first one's remap: old code
// under the new build's name, on 1.20.1 and Fabric up to 1.21.11 (26 Nov 2026).
fun heldVersion(jar: File) = java.security.MessageDigest.getInstance("SHA-256").digest(jar.readBytes())
    .joinToString("") { "%02x".format(it) }.take(16)
for (jar in localMods) {
    val notation = "floodlamps.local:${jar.nameWithoutExtension}:${heldVersion(jar)}"
    dependencies { add(runtimeConfiguration, notation) { isTransitive = false } }
}

plugins {
	id("net.fabricmc.fabric-loom")
	id("me.qoomon.git-versioning") version "6.4.4"
	id("org.sonarqube") version "7.6.0.18749"
	`maven-publish`
}

version = "0.0.0-SNAPSHOT"
gitVersioning.apply {
	refs {
		branch(".+") {
			version = $$"${ref}-SNAPSHOT"
		}
		tag("v(?<version>.*)") {
			version = $$"${ref.version}"
		}
	}

	rev {
		version = $$"${commit}"
	}
}

sonar {
	properties {
		property("sonar.projectKey", "PoulpY2K_protomech")
		property("sonar.organization", "poulp2k")
	}
}

tasks.named("jar") { enabled = false }

allprojects  {
	dependencyLocking {
		lockAllConfigurations()
		// Loom selects these libraries based on the operating system.
		ignoredDependencies.addAll(
			"ca.weblite:java-objc-bridge",
			"io.netty:netty-transport-native-epoll",
			"io.netty:netty-transport-native-kqueue",
		)
	}

	pluginManager.withPlugin("net.fabricmc.fabric-loom") {
		repositories.exclusiveContent {
			// Keep the verification exception for Loom-generated artifacts local.
			forRepositories(
				repositories.getByName("LoomGlobalMinecraft"),
				repositories.getByName("LoomLocalMinecraft"),
			)
			filter { includeGroup("net.minecraft") }
		}
	}

	repositories {
		exclusiveContent {
			forRepository {
				maven {
					name = "GeckoLib"
					url = uri("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/")
				}
			}
			filter { includeGroup("com.geckolib") }
		}
	}
}

val devMods = mapOf(
	"protomech-mechs" to ":mechs",
	"protomech-movement" to ":movement",
)

devMods.values.forEach { evaluationDependsOn(it) }

java {
	sourceCompatibility = JavaVersion.VERSION_25
	targetCompatibility = JavaVersion.VERSION_25
}


loom {
	splitEnvironmentSourceSets()

	mods {
		devMods.forEach { (modId, projectPath) ->
			val targetProject = project(projectPath)
			val targetSourceSets = targetProject.extensions.getByType<SourceSetContainer>()
			register(modId) {
				sourceSet(targetSourceSets.getByName("main"))
				sourceSet(targetSourceSets.getByName("client"))
			}
		}
	}

	runs.configureEach {
		runDirectory.set(rootProject.layout.projectDirectory.dir("run"))
		jvmArguments.add("-XX:+AllowEnhancedClassRedefinition")
		jvmArguments.add("-javaagent:\"C:\\Users\\poulpyy\\.gradle\\caches\\modules-2\\files-2.1\\net.fabricmc\\sponge-mixin\\0.17.5+mixin.0.8.7\\cef8519a91129d0c21fa03bb9378f0e8ca810e5\\sponge-mixin-0.17.5+mixin.0.8.7.jar\"")
	}
}

dependencies {
	val minecraftVersion = providers.gradleProperty("minecraft_version").get()
	val loaderVersion = providers.gradleProperty("loader_version").get()
	val fabricApiVersion = providers.gradleProperty("fabric_api_version").get()
	val geckolibVersion = providers.gradleProperty("geckolib_version").get()

	minecraft("com.mojang:minecraft:$minecraftVersion")
	implementation("net.fabricmc:fabric-loader:$loaderVersion")
	implementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
	implementation("com.geckolib:geckolib-fabric-$minecraftVersion:$geckolibVersion")

	devMods.values.forEach { projectPath ->
		val targetProject = rootProject.project(projectPath)
		val targetSourceSets = targetProject.extensions.getByType<SourceSetContainer>()

		implementation(targetSourceSets.getByName("main").output)
		add("clientImplementation", targetSourceSets.getByName("client").output)
	}

}

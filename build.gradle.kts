plugins {
	id("net.fabricmc.fabric-loom")
	id("me.qoomon.git-versioning") version "6.4.4"
	`maven-publish`
}

version = "0.0.0-SNAPSHOT"
gitVersioning.apply {
	updateGradleProperties = true
	refs {
		branch(".+") {
			version = $$"${ref}-SNAPSHOT"
		}
		tag("v(?<version>.*)") {
			version = $$"${ref.version}"
		}
	}

	// optional fallback configuration in case of no matching ref configuration
	rev {
		version = $$"${commit}"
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

loom {
	splitEnvironmentSourceSets()

	mods {
		register("protomech") {
			sourceSet(sourceSets.main.get())
			sourceSet(sourceSets.getByName("client"))
		}
	}

	runs.named("client") {
		jvmArguments.add("-XX:+AllowEnhancedClassRedefinition")
		jvmArguments.add("-javaagent:\"C:\\Users\\poulpyy\\.gradle\\caches\\modules-2\\files-2.1\\net.fabricmc\\sponge-mixin\\0.17.5+mixin.0.8.7\\cef8519a91129d0c21fa03bb9378f0e8ca810e5\\sponge-mixin-0.17.5+mixin.0.8.7.jar\"")
	}

	runs.named("server") {
		jvmArguments.add("-XX:+AllowEnhancedClassRedefinition")
		jvmArguments.add("-javaagent:\"C:\\Users\\poulpyy\\.gradle\\caches\\modules-2\\files-2.1\\net.fabricmc\\sponge-mixin\\0.17.5+mixin.0.8.7\\cef8519a91129d0c21fa03bb9378f0e8ca810e5\\sponge-mixin-0.17.5+mixin.0.8.7.jar\"")
	}
}

fabricApi {
	configureDataGeneration {
		client = true
		modId = "protomech"
	}
}

dependencies {
	// To change the versions see the gradle.properties file
	minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
	implementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")

	// Fabric API. This is technically optional, but you probably want it anyway.
	implementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
	implementation("com.geckolib:geckolib-fabric-${providers.gradleProperty("minecraft_version").get()}:${providers.gradleProperty("geckolib_version").get()}")

	val lombok = "org.projectlombok:lombok:${providers.gradleProperty("lombok_version").get()}"
	compileOnly(lombok)
	annotationProcessor(lombok)
	add("clientCompileOnly", lombok)
	add("clientAnnotationProcessor", lombok)
}

tasks.processResources {
	val version = version
	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 25
}

java {
	// Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the "build" task
	// if it is present.
	// If you remove this line, sources will not be generated.
	withSourcesJar()

	sourceCompatibility = JavaVersion.VERSION_25
	targetCompatibility = JavaVersion.VERSION_25
}

tasks.jar {
	val projectName = project.name
	inputs.property("projectName", projectName)

	from("LICENSE") {
		rename { "${it}_$projectName" }
	}
}

// configure the maven publication
publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			from(components["java"])
		}
	}

	// See https://docs.gradle.org/current/userguide/publishing_maven.html for information on how to set up publishing.
	repositories {
		// Add repositories to publish to here.
		// Notice: This block does NOT have the same function as the block in the top level.
		// The repositories here will be used for publishing your artifact, not for
		// retrieving dependencies.
	}
}

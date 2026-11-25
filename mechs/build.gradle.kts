plugins {
	id("net.fabricmc.fabric-loom")
	`maven-publish`
}

group = rootProject.group

base {
	archivesName.set("protomech-mechs")
}

loom {
	splitEnvironmentSourceSets()

	mods {
		register("protomech-mechs") {
			sourceSet(sourceSets.main.get())
			sourceSet(sourceSets.getByName("client"))
		}
	}

	runs.configureEach {
		runDirectory.set(rootProject.layout.projectDirectory.dir("run"))
		jvmArguments.add("-XX:+AllowEnhancedClassRedefinition")
		jvmArguments.add("-javaagent:\"C:\\Users\\poulpyy\\.gradle\\caches\\modules-2\\files-2.1\\net.fabricmc\\sponge-mixin\\0.17.5+mixin.0.8.7\\cef8519a91129d0c21fa03bb9378f0e8ca810e5\\sponge-mixin-0.17.5+mixin.0.8.7.jar\"")
	}
}

fabricApi {
	configureDataGeneration {
		client = true
		modId = "protomech-mechs"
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

	from(rootProject.file("LICENSE")) {
		rename { "${it}_$projectName" }
	}
}

// configure the maven publication
publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			artifactId = "protomech-mechs"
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

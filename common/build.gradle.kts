plugins {
    java
}

fun exportDirectory(name: String, sources: SourceDirectorySet) {
    val stage = tasks.register<Sync>("stage${name.replaceFirstChar { it.uppercase() }}") {
        from(sources)
        into(layout.buildDirectory.dir("shared/$name"))
    }
    configurations.consumable(name) {
        outgoing.artifact(stage.map { it.destinationDir }) {
            builtBy(stage)
            type = "directory"
        }
    }
}

exportDirectory("sharedJava", sourceSets.main.get().java)
exportDirectory("sharedResources", sourceSets.main.get().resources)

tasks.jar { enabled = false }

tasks.compileJava { enabled = false }

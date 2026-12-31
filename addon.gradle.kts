tasks.withType<JavaExec>().configureEach {
    if (name.startsWith("runClient") || name.startsWith("runServer")) {
        doFirst("seedDevFocusIds") {
            // Forbidden Magic and Thaumic Bases both default to 42 and 43.
            // Seed only new development configs. Keep existing worlds' IDs intact.
            val config = workingDir.resolve("config/ForbiddenMagic.cfg")
            if (!config.exists()) {
                config.parentFile.mkdirs()
                config.writeText(
                    """
                    "focus upgrades" {
                        I:Hellfire=84
                        I:Pandemonium=85
                    }
                    """.trimIndent() + "\n"
                )
            }
        }
    }
    if (name.startsWith("runServer")) {
        doFirst("stripClientOnlyMods") {
            // Declared inside the action so the configuration cache can serialize it
            val clientOnlyModIds = listOf("angelica", "ModularUI2")
            classpath = classpath.filter { file ->
                clientOnlyModIds.none { file.name.contains(it, ignoreCase = true) }
            }
        }
    }
}

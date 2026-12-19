plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.3-fabric"

stonecutter parameters {
    val (_, loader) = current.project.split('-', limit = 2)

    properties {
        tags(current.version, loader)
    }

    constants {
        match(loader, "fabric", "neoforge", "forge")
    }

    replacements {
        string(current.parsed < "26.1") {
            replace("accessWidener   v2  official", "accessWidener   v2  named")
        }
    }
}

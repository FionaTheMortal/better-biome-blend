import groovy.json.JsonGenerator
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.language.jvm.tasks.ProcessResources
import org.gradle.kotlin.dsl.getByType
import java.io.File

class ModSources(val roots: List<File>) {
    val javaDirs: List<File> get() = roots.map { File(it, "java") }.filter { it.isDirectory }
    val resourceDirs: List<File> get() = roots.map { File(it, "resources") }.filter { it.isDirectory }

    fun hasClass(className: String): Boolean {
        val path = className.replace('.', '/') + ".java"
        return javaDirs.any { File(it, path).isFile }
    }

    val mixinConfigs: Map<String, List<String>> by lazy {
        val packagePattern = Regex("\"package\"\\s*:\\s*\"([^\"]+)\"")
        resourceDirs.flatMap { dir -> dir.listFiles { f -> f.name.endsWith(".mixins.json") }.orEmpty().toList() }
            .associate { config ->
                val pkg = packagePattern.find(config.readText())?.groupValues?.get(1)
                    ?: throw GradleException("${config.name} has no \"package\" entry")
                val pkgPath = pkg.replace('.', '/')
                val classes = javaDirs.flatMap { javaDir ->
                    val pkgDir = File(javaDir, pkgPath)
                    pkgDir.walkTopDown().filter { it.isFile && it.extension == "java" }
                        .map { it.relativeTo(pkgDir).invariantSeparatorsPath.removeSuffix(".java").replace('/', '.') }
                        .toList()
                }.sorted()
                config.name to classes
            }
            .filterValues { it.isNotEmpty() }
            .toSortedMap()
    }
}

fun Project.modSources(loader: String, variants: List<String>): ModSources {
    val src = rootProject.file("src")
    val missing = variants.filterNot { File(src, "variants/$it").isDirectory }
    if (missing.isNotEmpty()) {
        throw GradleException("Unknown variants for ${project.name}: $missing")
    }
    val extraRoots = listOf("loader/$loader") + variants.map { "variants/$it" }

    // NOTE: Paths relative to the target project, otherwise Stonecutter doesn't process them
    val main = extensions.getByType<SourceSetContainer>().getByName("main")
    for (root in extraRoots) {
        main.java.srcDir(file("src/$root/java"))
        main.resources.srcDir(file("src/$root/resources"))
    }
    return ModSources(listOf(File(src, "main")) + extraRoots.map { File(src, it) })
}

fun changelogNotes(file: File, version: String): String {
    val lines = file.readLines()
    val start = lines.indexOfFirst { it.trim() == "## $version" }
    val end = (start + 1 until lines.size).firstOrNull { lines[it].startsWith("## ") } ?: lines.size
    val notes = if (start < 0) "" else lines.subList(start + 1, end).joinToString("\n").trim()
    if (notes.isEmpty()) {
        throw GradleException("CHANGELOG.md has no \"## $version\" section")
    }
    return notes
}

fun ProcessResources.editJson(path: String, edit: MutableMap<String, Any?>.() -> Unit) {
    doLast {
        val file = File(destinationDir, path)
        if (!file.isFile) return@doLast
        @Suppress("UNCHECKED_CAST")
        val json = LinkedHashMap(JsonSlurper().parse(file) as Map<String, Any?>)
        json.edit()
        val text = JsonGenerator.Options().disableUnicodeEscaping().build().toJson(json)
        file.writeText(JsonOutput.prettyPrint(text, true) + "\n")
    }
}

package com.binitech.alerts.architecture

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.readLines
import kotlin.test.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class HexagonalArchitectureTest {

    private val root = Path.of("src/main/kotlin/com/binitech/alerts")

    private val coreAllowed = listOf(
        "java.",
        "kotlin.",
        "org.slf4j.",
        "com.binitech.alerts.domain",
        "com.binitech.alerts.application",
    )

    private val qualifiedReference =
        Regex("""\b(org\.springframework|tools\.jackson|com\.fasterxml|org\.bson|com\.binitech\.alerts\.(adapters|config))\.""")

    @Test
    @DisplayName("Domínio e aplicação só dependem do JDK, do Kotlin, do SLF4J e do próprio núcleo")
    fun coreDependsOnlyOnItself() {
        val violations = (sources("domain") + sources("application")).flatMap { file ->
            val lines = file.readLines()
            val imports = lines.filter { it.startsWith("import ") }
                .map { it.removePrefix("import ").substringBefore(" as ").trim() }
                .filterNot { imported -> coreAllowed.any { imported.startsWith(it) } }
                .map { "${root.relativize(file)} importa $it" }
            val qualified = lines.filterNot { it.startsWith("import ") || it.startsWith("package ") }
                .mapNotNull { qualifiedReference.find(it)?.value }
                .map { "${root.relativize(file)} cita $it" }
            imports + qualified
        }
        assertTrue(violations.isEmpty(), violations.joinToString("\n"))
    }

    @Test
    @DisplayName("Adaptadores de entrada não dependem de adaptadores de saída")
    fun inboundDoesNotUseOutbound() {
        val violations = sources("adapters/inbound").flatMap { file ->
            file.readLines().filter { it.contains("com.binitech.alerts.adapters.outbound") }
                .map { "${root.relativize(file)}: ${it.trim()}" }
        }
        assertTrue(violations.isEmpty(), violations.joinToString("\n"))
    }

    private fun sources(layer: String): List<Path> =
        Files.walk(root.resolve(layer)).use { paths ->
            paths.filter { it.extension == "kt" }.toList()
        }
}

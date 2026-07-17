package com.classnotes.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.classnotes.ai.ui.theme.ElectricBlue
import com.classnotes.ai.ui.theme.GlassWhite
import com.classnotes.ai.ui.theme.TextPrimary
import com.classnotes.ai.ui.theme.TextSecondary
import com.classnotes.ai.ui.theme.VioletPrimary

/**
 * Renderizador de Markdown liviano y sin dependencias externas.
 * Cubre el subconjunto que produce el prompt de NvidiaRepository: frontmatter YAML,
 * encabezados (#, ##, ###), reglas horizontales (---), listas con viñetas,
 * tablas con pipes, negritas (**), cursivas (*) y código (`).
 */
@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier
) {
    val blocks = remember(markdown) { parseMarkdown(markdown) }

    Column(modifier = modifier) {
        blocks.forEach { block ->
            when (block) {
                is MdBlock.Heading -> {
                    Spacer(Modifier.height(if (block.level == 1) 4.dp else 12.dp))
                    Text(
                        text = parseInline(block.text),
                        color = if (block.level == 1) TextPrimary else VioletPrimary,
                        fontSize = when (block.level) {
                            1 -> 24.sp
                            2 -> 19.sp
                            else -> 16.sp
                        },
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                }
                is MdBlock.Paragraph -> {
                    Text(
                        text = parseInline(block.text),
                        color = TextPrimary,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(8.dp))
                }
                is MdBlock.BulletItem -> {
                    Row(modifier = Modifier.padding(bottom = 6.dp)) {
                        Text("•  ", color = VioletPrimary, fontSize = 15.sp)
                        Text(
                            text = parseInline(block.text),
                            color = TextPrimary,
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        )
                    }
                }
                is MdBlock.Rule -> {
                    Spacer(Modifier.height(4.dp))
                    Divider(color = GlassWhite, thickness = 1.dp)
                    Spacer(Modifier.height(8.dp))
                }
                is MdBlock.Table -> {
                    MarkdownTable(block)
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun MarkdownTable(table: MdBlock.Table) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(GlassWhite)
            .padding(4.dp)
    ) {
        TableRow(cells = table.header, isHeader = true)
        table.rows.forEach { row ->
            Divider(color = GlassWhite, thickness = 1.dp)
            TableRow(cells = row, isHeader = false)
        }
    }
}

@Composable
private fun TableRow(cells: List<String>, isHeader: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        cells.forEach { cell ->
            Text(
                text = parseInline(cell),
                modifier = Modifier.weight(1f),
                color = if (isHeader) ElectricBlue else TextPrimary,
                fontSize = 14.sp,
                fontWeight = if (isHeader) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

private sealed interface MdBlock {
    data class Heading(val level: Int, val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
    data class BulletItem(val text: String) : MdBlock
    object Rule : MdBlock
    data class Table(val header: List<String>, val rows: List<List<String>>) : MdBlock
}

private fun parseMarkdown(raw: String): List<MdBlock> {
    val lines = raw.replace("\r\n", "\n").split("\n")
    val blocks = mutableListOf<MdBlock>()
    var i = 0

    // Saltar frontmatter YAML (--- ... ---) al inicio
    if (lines.isNotEmpty() && lines[0].trim() == "---") {
        var j = 1
        while (j < lines.size && lines[j].trim() != "---") j++
        if (j < lines.size) i = j + 1
    }

    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()

        when {
            trimmed.isEmpty() -> i++

            trimmed == "---" || trimmed == "***" || trimmed == "___" -> {
                blocks.add(MdBlock.Rule)
                i++
            }

            trimmed.startsWith("#") -> {
                val level = trimmed.takeWhile { it == '#' }.length.coerceAtMost(3)
                blocks.add(MdBlock.Heading(level, trimmed.drop(level).trim()))
                i++
            }

            trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                blocks.add(MdBlock.BulletItem(trimmed.drop(2).trim()))
                i++
            }

            isTableRow(trimmed) -> {
                val tableLines = mutableListOf<String>()
                while (i < lines.size && isTableRow(lines[i].trim())) {
                    tableLines.add(lines[i].trim())
                    i++
                }
                parseTable(tableLines)?.let { blocks.add(it) }
            }

            else -> {
                blocks.add(MdBlock.Paragraph(trimmed))
                i++
            }
        }
    }
    return blocks
}

private fun isTableRow(line: String): Boolean =
    line.startsWith("|") && line.count { it == '|' } >= 2

private fun isSeparatorRow(line: String): Boolean =
    line.replace("|", "").replace("-", "").replace(":", "").isBlank() && line.contains("-")

private fun splitCells(line: String): List<String> =
    line.trim().trim('|').split("|").map { it.trim() }

private fun parseTable(tableLines: List<String>): MdBlock.Table? {
    if (tableLines.isEmpty()) return null
    val header = splitCells(tableLines[0])
    val rows = tableLines
        .drop(1)
        .filterNot { isSeparatorRow(it) }
        .map { splitCells(it) }
    return MdBlock.Table(header, rows)
}

/** Convierte negritas (**), cursivas (*) y código (`) en un AnnotatedString. */
private fun parseInline(text: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(text.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    append(text.substring(i)); i = text.length
                }
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end != -1) {
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            color = ElectricBlue,
                            background = GlassWhite
                        )
                    ) {
                        append(text.substring(i + 1, end))
                    }
                    i = end + 1
                } else {
                    append(text.substring(i)); i = text.length
                }
            }
            text[i] == '*' -> {
                val end = text.indexOf('*', i + 1)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Medium, color = TextSecondary)) {
                        append(text.substring(i + 1, end))
                    }
                    i = end + 1
                } else {
                    append(text.substring(i)); i = text.length
                }
            }
            else -> {
                append(text[i]); i++
            }
        }
    }
}

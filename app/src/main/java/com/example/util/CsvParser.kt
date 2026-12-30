package com.example.util

import android.content.Context

data class CsvTable(
    val headers: List<String>,
    val rows: List<List<String>>
) {
    val columnCount: Int get() = headers.size
    val rowCount: Int get() = rows.size
}

object CsvParser {

    fun loadFromAssets(context: Context, assetFileName: String): CsvTable {
        val raw = runCatching {
            context.assets.open(assetFileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrDefault("")
        return parse(raw)
    }

    /**
     * RFC-4180 compliant parser handling quoted fields, escaped quotes (""),
     * embedded commas, and embedded CRLF/LF newlines inside cells.
     */
    fun parse(content: String): CsvTable {
        if (content.isBlank()) return CsvTable(emptyList(), emptyList())

        val records = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val currentField = StringBuilder()
        var inQuotes = false
        var i = 0
        val len = content.length

        while (i < len) {
            val ch = content[i]
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < len && content[i + 1] == '"') {
                        currentField.append('"')
                        i += 2
                        continue
                    } else {
                        inQuotes = false
                    }
                } else {
                    currentField.append(ch)
                }
            } else {
                when (ch) {
                    '"' -> inQuotes = true
                    ',' -> {
                        currentRow.add(currentField.toString().trim())
                        currentField.clear()
                    }
                    '\r' -> {
                        if (i + 1 < len && content[i + 1] == '\n') i++
                        currentRow.add(currentField.toString().trim())
                        currentField.clear()
                        if (currentRow.any { it.isNotEmpty() }) {
                            records.add(currentRow.toList())
                        }
                        currentRow.clear()
                    }
                    '\n' -> {
                        currentRow.add(currentField.toString().trim())
                        currentField.clear()
                        if (currentRow.any { it.isNotEmpty() }) {
                            records.add(currentRow.toList())
                        }
                        currentRow.clear()
                    }
                    else -> currentField.append(ch)
                }
            }
            i++
        }

        if (currentField.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(currentField.toString().trim())
            if (currentRow.any { it.isNotEmpty() }) {
                records.add(currentRow.toList())
            }
        }

        if (records.isEmpty()) return CsvTable(emptyList(), emptyList())
        val headers = records.first()
        val colCount = headers.size
        val rows = records.drop(1).map { row ->
            if (row.size >= colCount) row.take(colCount)
            else row + List(colCount - row.size) { "" }
        }
        return CsvTable(headers = headers, rows = rows)
    }

    /**
     * Extracts individual HTTP(S) URLs from a raw CSV cell, safely splitting glued URLs
     * such as "https://.../a/https://.../b/".
     */
    fun extractUrls(text: String): List<String> {
        if (!text.contains("http://") && !text.contains("https://")) return emptyList()
        val normalized = text
            .replace("http://", "\nhttp://")
            .replace("https://", "\nhttps://")
        val regex = Regex("""https?://[^\s,;"]+""")
        return regex.findAll(normalized)
            .map { it.value.trimEnd('.', ',', ';', ')', ']') }
            .distinct()
            .toList()
    }
}

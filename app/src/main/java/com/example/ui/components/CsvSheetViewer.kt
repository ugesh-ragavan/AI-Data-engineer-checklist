package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.JourneyTheme
import com.example.util.CsvParser
import com.example.util.CsvTable

private val EXCEL_GREEN = Color(0xFF1D6F42)
private val ROW_GUTTER_WIDTH = 38.dp
private val CELL_HEIGHT = 68.dp
private val HEADER_HEIGHT = 36.dp
private val COL_LETTER_HEIGHT = 24.dp
private val PREVIEW_ROW_COUNT = 4

private data class SelectedCell(
    val rowNumber: Int,
    val columnLetter: String,
    val header: String,
    val value: String
)

private fun columnWidthFor(index: Int): Dp = when (index) {
    0 -> 58.dp   // Day
    1 -> 158.dp  // Focus Area
    2 -> 240.dp  // Topics to Learn
    3 -> 210.dp  // Practice Task
    4 -> 260.dp  // Resources / Questions
    else -> 180.dp
}

private fun columnLetterFor(index: Int): String =
    ('A' + index.coerceIn(0, 25)).toString()

@Composable
fun ProRoadmapCsvSection(
    assetFileName: String = "de_roadmap_azure.csv",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extra = JourneyTheme.extraColors
    val table = remember(assetFileName) {
        CsvParser.loadFromAssets(context, assetFileName)
    }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showAllInline by rememberSaveable { mutableStateOf(false) }
    var showFullScreen by rememberSaveable { mutableStateOf(false) }
    var selectedCell by remember { mutableStateOf<SelectedCell?>(null) }

    val filteredRows = remember(table, searchQuery) {
        val q = searchQuery.trim()
        val indexed = table.rows.mapIndexed { idx, row -> (idx + 2) to row } // Excel row 1 is header
        if (q.isEmpty()) indexed
        else indexed.filter { (_, row) ->
            row.any { it.contains(q, ignoreCase = true) }
        }
    }

    if (table.headers.isEmpty()) return

    val inlineRows = if (showAllInline) filteredRows else filteredRows.take(PREVIEW_ROW_COUNT)
    val horizontalScroll = rememberScrollState()

    JourneyCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pro_csv_viewer_card"),
        borderColor = extra.cardBorder,
        shadowColor = extra.hardShadow,
        containerColor = MaterialTheme.colorScheme.surface,
        contentPadding = 14.dp,
        shadowOffset = 3.dp,
        borderWidth = 1.8.dp,
        cornerRadius = 20.dp
    ) {
        // Card Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = EXCEL_GREEN,
                    border = BorderStroke(1.5.dp, extra.inkStroke)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.TableChart,
                            contentDescription = "CSV spreadsheet view",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Direct Sheet View (CSV)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${filteredRows.size} of ${table.rowCount} rows • ${table.columnCount} cols • Tap any cell",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = { showFullScreen = true },
                modifier = Modifier.testTag("csv_expand_fullscreen_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInFull,
                    contentDescription = "Open full-screen Excel sheet",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search box
        CsvSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Excel-style Grid (pinned row numbers + synced horizontal scrolling columns A–E)
        val gridLineColor = extra.cardBorder.copy(alpha = if (extra.isDark) 0.45f else 0.35f)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.4.dp, extra.cardBorder.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
        ) {
            // Sticky Column Letters + Header Row
            CsvHeaderBlock(
                headers = table.headers,
                horizontalScroll = horizontalScroll,
                gridLineColor = gridLineColor
            )

            if (inlineRows.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching rows for \"$searchQuery\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textMuted
                    )
                }
            } else {
                inlineRows.forEachIndexed { idx, (excelRowNum, row) ->
                    CsvDataRow(
                        excelRowNum = excelRowNum,
                        headers = table.headers,
                        cells = row,
                        isEven = idx % 2 == 1,
                        horizontalScroll = horizontalScroll,
                        gridLineColor = gridLineColor,
                        onCellClick = { selectedCell = it }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Inline expand / Full-screen controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (filteredRows.size > PREVIEW_ROW_COUNT) {
                TextButton(
                    onClick = { showAllInline = !showAllInline },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("csv_toggle_all_inline_button")
                ) {
                    Text(
                        text = if (showAllInline) {
                            "Show Top $PREVIEW_ROW_COUNT Rows"
                        } else {
                            "Show All ${filteredRows.size} Rows"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            ComicActionButton(
                onClick = { showFullScreen = true },
                containerColor = EXCEL_GREEN,
                contentColor = Color.White,
                cornerRadius = 50.dp,
                height = 44.dp,
                shadowOffset = 2.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                fillWidth = filteredRows.size <= PREVIEW_ROW_COUNT,
                modifier = if (filteredRows.size > PREVIEW_ROW_COUNT) Modifier.weight(1f) else Modifier,
                testTag = "csv_open_full_sheet_button"
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInFull,
                    contentDescription = "Open full sheet",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Full Sheet",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showFullScreen) {
        FullScreenCsvSheetDialog(
            table = table,
            initialQuery = searchQuery,
            onDismiss = { showFullScreen = false }
        )
    }

    selectedCell?.let { cell ->
        CsvCellDetailDialog(
            cell = cell,
            onDismiss = { selectedCell = null }
        )
    }
}

@Composable
private fun FullScreenCsvSheetDialog(
    table: CsvTable,
    initialQuery: String,
    onDismiss: () -> Unit
) {
    val extra = JourneyTheme.extraColors
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var selectedCell by remember { mutableStateOf<SelectedCell?>(null) }
    val horizontalScroll = rememberScrollState()

    val filteredRows = remember(table, query) {
        val q = query.trim()
        val indexed = table.rows.mapIndexed { idx, row -> (idx + 2) to row }
        if (q.isEmpty()) indexed
        else indexed.filter { (_, row) -> row.any { it.contains(q, ignoreCase = true) } }
    }
    val gridLineColor = extra.cardBorder.copy(alpha = if (extra.isDark) 0.45f else 0.35f)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Excel-style sheet toolbar
                Surface(
                    color = EXCEL_GREEN,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TableChart,
                                contentDescription = "Excel sheet",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "DE_ROADMAP_azure.csv",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${filteredRows.size} rows • ${table.columnCount} columns • Tap any cell to read/open links",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("csv_fullscreen_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close sheet viewer",
                                tint = Color.White
                            )
                        }
                    }
                }

                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    CsvSearchBar(query = query, onQueryChange = { query = it })
                }

                // Pinned column headers + scrollable spreadsheet rows
                CsvHeaderBlock(
                    headers = table.headers,
                    horizontalScroll = horizontalScroll,
                    gridLineColor = gridLineColor
                )

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    itemsIndexed(
                        items = filteredRows,
                        key = { _, pair -> pair.first }
                    ) { idx, (excelRowNum, row) ->
                        CsvDataRow(
                            excelRowNum = excelRowNum,
                            headers = table.headers,
                            cells = row,
                            isEven = idx % 2 == 1,
                            horizontalScroll = horizontalScroll,
                            gridLineColor = gridLineColor,
                            onCellClick = { selectedCell = it }
                        )
                    }
                }
            }
        }
    }

    selectedCell?.let { cell ->
        CsvCellDetailDialog(
            cell = cell,
            onDismiss = { selectedCell = null }
        )
    }
}

@Composable
private fun CsvSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = "Search day, SQL, PySpark, Azure, links...",
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search sheet",
                modifier = Modifier.size(18.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("csv_search_input")
    )
}

@Composable
private fun CsvHeaderBlock(
    headers: List<String>,
    horizontalScroll: androidx.compose.foundation.ScrollState,
    gridLineColor: Color
) {
    val extra = JourneyTheme.extraColors
    val letterBg = if (extra.isDark) Color(0xFF23273A) else Color(0xFFE7EAE6)
    val headerBg = if (extra.isDark) Color(0xFF1F4D34) else Color(0xFFD9EBDD)

    Column(modifier = Modifier.fillMaxWidth()) {
        // Row 0: Excel Column Letters (A, B, C, D, E)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(COL_LETTER_HEIGHT)
                .background(letterBg)
        ) {
            Box(
                modifier = Modifier
                    .width(ROW_GUTTER_WIDTH)
                    .height(COL_LETTER_HEIGHT)
                    .border(0.5.dp, gridLineColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textMuted,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(modifier = Modifier.horizontalScroll(horizontalScroll)) {
                headers.indices.forEach { colIdx ->
                    Box(
                        modifier = Modifier
                            .width(columnWidthFor(colIdx))
                            .height(COL_LETTER_HEIGHT)
                            .border(0.5.dp, gridLineColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = columnLetterFor(colIdx),
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textMuted,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Row 1: Actual CSV Header Names
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(HEADER_HEIGHT)
                .background(headerBg)
        ) {
            Box(
                modifier = Modifier
                    .width(ROW_GUTTER_WIDTH)
                    .height(HEADER_HEIGHT)
                    .background(letterBg)
                    .border(0.5.dp, gridLineColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "1",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textMuted,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(modifier = Modifier.horizontalScroll(horizontalScroll)) {
                headers.forEachIndexed { colIdx, title ->
                    Box(
                        modifier = Modifier
                            .width(columnWidthFor(colIdx))
                            .height(HEADER_HEIGHT)
                            .border(0.5.dp, gridLineColor)
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (extra.isDark) Color(0xFFEAF7EE) else Color(0xFF103B23),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CsvDataRow(
    excelRowNum: Int,
    headers: List<String>,
    cells: List<String>,
    isEven: Boolean,
    horizontalScroll: androidx.compose.foundation.ScrollState,
    gridLineColor: Color,
    onCellClick: (SelectedCell) -> Unit
) {
    val extra = JourneyTheme.extraColors
    val gutterBg = if (extra.isDark) Color(0xFF23273A) else Color(0xFFF0F2EF)
    val rowBg = when {
        isEven && extra.isDark -> Color(0xFF1C2030)
        isEven -> Color(0xFFF6F8F5)
        else -> MaterialTheme.colorScheme.surface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(CELL_HEIGHT)
            .background(rowBg)
    ) {
        // Pinned Excel Row Number
        Box(
            modifier = Modifier
                .width(ROW_GUTTER_WIDTH)
                .height(CELL_HEIGHT)
                .background(gutterBg)
                .border(0.5.dp, gridLineColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = excelRowNum.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = extra.textMuted,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }

        // Horizontally scrollable cells A..E
        Row(modifier = Modifier.horizontalScroll(horizontalScroll)) {
            cells.forEachIndexed { colIdx, value ->
                val hasUrl = value.contains("http://") || value.contains("https://")
                Box(
                    modifier = Modifier
                        .width(columnWidthFor(colIdx))
                        .height(CELL_HEIGHT)
                        .border(0.5.dp, gridLineColor)
                        .clickable {
                            onCellClick(
                                SelectedCell(
                                    rowNumber = excelRowNum,
                                    columnLetter = columnLetterFor(colIdx),
                                    header = headers.getOrElse(colIdx) { columnLetterFor(colIdx) },
                                    value = value
                                )
                            )
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    contentAlignment = if (colIdx == 0) Alignment.Center else Alignment.TopStart
                ) {
                    Text(
                        text = value.ifBlank { "—" },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = when {
                            colIdx == 0 -> FontWeight.Bold
                            colIdx == 1 -> FontWeight.SemiBold
                            else -> FontWeight.Normal
                        },
                        color = when {
                            value.isBlank() -> extra.textMuted.copy(alpha = 0.55f)
                            hasUrl -> if (extra.isDark) Color(0xFF7AD7F0) else Color(0xFF0B57D0)
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = if (colIdx == 0) TextAlign.Center else TextAlign.Start
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CsvCellDetailDialog(
    cell: SelectedCell,
    onDismiss: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val extra = JourneyTheme.extraColors
    val urls = remember(cell.value) { CsvParser.extractUrls(cell.value) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = EXCEL_GREEN
                ) {
                    Text(
                        text = "${cell.columnLetter}${cell.rowNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = cell.header,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = cell.value.ifBlank { "(Empty cell)" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (cell.value.isBlank()) extra.textMuted else MaterialTheme.colorScheme.onSurface
                )
                if (urls.isNotEmpty()) {
                    HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.25f))
                    Text(
                        text = "LINKS (${urls.size})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = extra.textMuted
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        urls.forEach { url ->
                            val short = remember(url) {
                                when {
                                    "leetcode.com/problems/" in url -> {
                                        "LC: " + url.substringAfter("/problems/").substringBefore('/').replace('-', ' ')
                                    }
                                    "youtube.com" in url || "youtu.be" in url -> "YouTube"
                                    else -> url.substringAfter("://").substringBefore('/').removePrefix("www.")
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { runCatching { uriHandler.openUri(url) } },
                                shape = RoundedCornerShape(50),
                                color = extra.badgeCyan.copy(alpha = if (extra.isDark) 0.25f else 0.4f),
                                border = BorderStroke(1.2.dp, extra.inkStroke.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = short,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = "Open link",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JourneyTheme
import java.util.Locale

data class ResourceLink(
    val url: String,
    val label: String,
    val kind: LinkKind
)

enum class LinkKind { LEETCODE, VIDEO, DOCS }

data class ParsedResourceNote(
    val taskText: String?,
    val textNotes: List<String>,
    val links: List<ResourceLink>
) {
    val isRich: Boolean get() = links.isNotEmpty() || taskText != null || textNotes.size > 1
}

fun isRichResourceNote(raw: String): Boolean =
    raw.contains('\n') || raw.contains("http://") || raw.contains("https://") || raw.startsWith("Task:")

fun parseResourceNote(raw: String): ParsedResourceNote {
    val lines = raw.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
    var taskText: String? = null
    val notes = mutableListOf<String>()
    val links = mutableListOf<ResourceLink>()
    val seenUrls = mutableSetOf<String>()

    for (line in lines) {
        when {
            line.startsWith("Task:", ignoreCase = true) -> {
                taskText = line.substringAfter(':').trim().ifEmpty { null }
            }
            line.startsWith("http://") || line.startsWith("https://") -> {
                if (seenUrls.add(line)) {
                    links.add(
                        ResourceLink(
                            url = line,
                            label = formatLinkLabel(line),
                            kind = detectLinkKind(line)
                        )
                    )
                }
            }
            else -> notes.add(line)
        }
    }
    return ParsedResourceNote(taskText = taskText, textNotes = notes, links = links)
}

private fun detectLinkKind(url: String): LinkKind {
    val lower = url.lowercase(Locale.ROOT)
    return when {
        "leetcode.com" in lower -> LinkKind.LEETCODE
        "youtube.com" in lower || "youtu.be" in lower -> LinkKind.VIDEO
        else -> LinkKind.DOCS
    }
}

private fun formatLinkLabel(url: String): String {
    val lower = url.lowercase(Locale.ROOT)
    return when {
        "leetcode.com/problems/" in lower -> {
            val slug = url.substringAfter("/problems/").substringBefore('/').substringBefore('?')
            val clean = slug.replace('-', ' ').trim()
            if (clean.isEmpty()) "LeetCode"
            else "LC: " + clean.replaceFirstChar { it.titlecase(Locale.ROOT) }
        }
        "leetcode.com/problemset/" in lower -> "LeetCode DB Set"
        "youtube.com" in lower || "youtu.be" in lower -> {
            if ("list=" in lower) "YouTube Playlist" else "YouTube Video"
        }
        "learn.microsoft.com" in lower -> "Microsoft Learn"
        "docs.databricks.com" in lower -> "Databricks Docs"
        "community.databricks.com" in lower -> "Databricks Community"
        "spark.apache.org" in lower -> "Spark Docs"
        "airflow.apache.org" in lower -> "Airflow Docs"
        "w3schools.com" in lower -> "W3Schools SQL"
        "geeksforgeeks.org" in lower -> {
            val tail = url.trimEnd('/').substringAfterLast('/').substringBefore('?').replace('-', ' ')
            if (tail.isBlank()) "GeeksforGeeks" else "GFG: ${tail.replaceFirstChar { it.titlecase(Locale.ROOT) }}"
        }
        "aws.amazon.com" in lower -> "AWS Getting Started"
        "docs.aws.amazon.com" in lower -> "AWS Glue Docs"
        "regexone.com" in lower -> "RegexOne"
        "requests.readthedocs.io" in lower -> "Requests Docs"
        "ibm.com" in lower -> "IBM ETL Guide"
        "integrate.io" in lower -> "ETL vs ELT"
        "snowflake.com" in lower -> "Snowflake DW Guide"
        "builtin.com" in lower -> "Advanced SQL"
        "ambitionbox.com" in lower -> "AmbitionBox Qs"
        "datacamp.com" in lower -> "DataCamp DW Qs"
        else -> url.substringAfter("://").substringBefore('/').removePrefix("www.")
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoadmapResourcesSection(
    itemKey: Long,
    rawNote: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val extra = JourneyTheme.extraColors
    val uriHandler = LocalUriHandler.current
    val parsed = remember(rawNote) { parseResourceNote(rawNote) }
    var expanded by rememberSaveable(itemKey) { mutableStateOf(false) }

    val summaryLabel = remember(parsed) {
        val parts = buildList {
            if (parsed.taskText != null) add("Task")
            if (parsed.links.isNotEmpty()) add("${parsed.links.size} ${if (parsed.links.size == 1) "link" else "links"}")
            if (parsed.links.isEmpty() && parsed.textNotes.isNotEmpty()) add("Notes")
        }
        if (parts.isEmpty()) "Details" else parts.joinToString(" • ")
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable { expanded = !expanded }
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Hide practice and links" else "Show practice and links",
                tint = extra.textMuted,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = summaryLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                parsed.taskText?.let { task ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accentColor.copy(alpha = if (extra.isDark) 0.16f else 0.22f),
                        border = BorderStroke(1.2.dp, extra.cardBorder.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Text(
                                text = "PRACTICE TASK",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = extra.textMuted
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = task,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                parsed.textNotes.forEach { note ->
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textMuted
                    )
                }

                if (parsed.links.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        parsed.links.forEach { link ->
                            val icon = when (link.kind) {
                                LinkKind.LEETCODE -> Icons.Rounded.Code
                                LinkKind.VIDEO -> Icons.Rounded.PlayCircleOutline
                                LinkKind.DOCS -> Icons.Rounded.MenuBook
                            }
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        runCatching { uriHandler.openUri(link.url) }
                                    },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                border = BorderStroke(1.2.dp, extra.cardBorder.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = link.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = "Open link",
                                        tint = extra.textMuted,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

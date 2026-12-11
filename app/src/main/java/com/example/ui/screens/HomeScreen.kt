package com.example.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HistoryEntity
import com.example.ui.components.CalcProLogoBadge
import com.example.ui.navigation.CalcProRoutes
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyAccent
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlue

private data class ToolTile(
    val route: String,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val icon: ImageVector,
    val accentTint: Color,
    val testTag: String
)

@Composable
fun HomeScreen(
    latestHistory: HistoryEntity?,
    onNavigate: (String) -> Unit
) {
    val calculatorTools = listOf(
        ToolTile(
            route = CalcProRoutes.STANDARD,
            titleRes = R.string.tool_standard,
            descRes = R.string.tool_standard_desc,
            icon = Icons.Filled.Calculate,
            accentTint = RoyalBlue,
            testTag = "card_standard"
        ),
        ToolTile(
            route = CalcProRoutes.SCIENTIFIC,
            titleRes = R.string.tool_scientific,
            descRes = R.string.tool_scientific_desc,
            icon = Icons.Filled.Functions,
            accentTint = NavyAccent,
            testTag = "card_scientific"
        ),
        ToolTile(
            route = CalcProRoutes.GST,
            titleRes = R.string.tool_gst,
            descRes = R.string.tool_gst_desc,
            icon = Icons.Filled.ReceiptLong,
            accentTint = Color(0xFF0277BD),
            testTag = "card_gst"
        ),
        ToolTile(
            route = CalcProRoutes.DISCOUNT,
            titleRes = R.string.tool_discount,
            descRes = R.string.tool_discount_desc,
            icon = Icons.Filled.Percent,
            accentTint = Color(0xFF0D47A1),
            testTag = "card_discount"
        )
    )

    val converterTools = listOf(
        ToolTile(
            route = CalcProRoutes.UNIT,
            titleRes = R.string.tool_unit,
            descRes = R.string.tool_unit_desc,
            icon = Icons.Filled.Straighten,
            accentTint = Color(0xFF1565C0),
            testTag = "card_unit"
        ),
        ToolTile(
            route = CalcProRoutes.CURRENCY,
            titleRes = R.string.tool_currency,
            descRes = R.string.tool_currency_desc,
            icon = Icons.Filled.CurrencyExchange,
            accentTint = Color(0xFF00695C),
            testTag = "card_currency"
        )
    )

    val utilityTools = listOf(
        ToolTile(
            route = CalcProRoutes.HISTORY,
            titleRes = R.string.tool_history,
            descRes = R.string.tool_history_desc,
            icon = Icons.Filled.History,
            accentTint = NavyDeep,
            testTag = "card_history"
        ),
        ToolTile(
            route = CalcProRoutes.SETTINGS,
            titleRes = R.string.tool_settings,
            descRes = R.string.tool_settings_desc,
            icon = Icons.Filled.Settings,
            accentTint = Color(0xFF283593),
            testTag = "card_settings"
        )
    )

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val columns = when {
                maxWidth >= 840.dp -> 4
                maxWidth >= 600.dp -> 3
                else -> 2
            }

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    HomeHeroHeader(
                        onOpenHistory = { onNavigate(CalcProRoutes.HISTORY) },
                        onOpenSettings = { onNavigate(CalcProRoutes.SETTINGS) }
                    )
                }

                item {
                    RecentCalculationCard(
                        latestHistory = latestHistory,
                        onClick = { onNavigate(CalcProRoutes.HISTORY) }
                    )
                }

                item {
                    SectionTitle(text = stringResource(R.string.home_section_calculators))
                    Spacer(modifier = Modifier.height(10.dp))
                    ToolGrid(
                        tools = calculatorTools,
                        columns = columns,
                        onNavigate = onNavigate
                    )
                }

                item {
                    SectionTitle(text = stringResource(R.string.home_section_converters))
                    Spacer(modifier = Modifier.height(10.dp))
                    ToolGrid(
                        tools = converterTools,
                        columns = columns.coerceAtMost(2).let { if (columns >= 3) 2 else it },
                        onNavigate = onNavigate
                    )
                }

                item {
                    SectionTitle(text = stringResource(R.string.home_section_tools))
                    Spacer(modifier = Modifier.height(10.dp))
                    ToolGrid(
                        tools = utilityTools,
                        columns = 2,
                        onNavigate = onNavigate
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeroHeader(
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val gradient = Brush.linearGradient(
        colors = listOf(NavyDeep, NavyAccent, RoyalBlue)
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(gradient)
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CalcProLogoBadge(size = 52.dp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.home_welcome_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFBFDBFE)
                        )
                    }
                }
                Row {
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("header_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = stringResource(R.string.tool_history),
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("header_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.tool_settings),
                            tint = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(50)
                )
            ) {
                Text(
                    text = stringResource(R.string.free_badge),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun RecentCalculationCard(
    latestHistory: HistoryEntity?,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("home_recent_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_recent_calculation),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (latestHistory != null) {
                    Text(
                        text = "${latestHistory.expression} = ${latestHistory.result}",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = stringResource(R.string.home_no_recent),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = stringResource(R.string.tool_history),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun ToolGrid(
    tools: List<ToolTile>,
    columns: Int,
    onNavigate: (String) -> Unit
) {
    val rows = tools.chunked(columns)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        rows.forEach { rowTools ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowTools.forEach { tool ->
                    ToolCard(
                        tool = tool,
                        onClick = { onNavigate(tool.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(columns - rowTools.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ToolCard(
    tool: ToolTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(tool.testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(tool.accentTint.copy(alpha = 0.13f))
            ) {
                Icon(
                    imageVector = tool.icon,
                    contentDescription = stringResource(tool.titleRes),
                    tint = tool.accentTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(tool.titleRes),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(tool.descRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

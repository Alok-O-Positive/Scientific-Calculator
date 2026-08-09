package com.example.ui.calculator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HistoryItem
import com.example.math.AngleMode
import com.example.math.MathEvaluator
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScientificCalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier,
    onNavigateToGraphWithFunc: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val historyList by viewModel.historyItems.collectAsState()
    var showHistorySheet by remember { mutableStateOf(false) }
    var selectedFuncCategory by remember { mutableIntStateOf(0) } // 0: Standard/Trig, 1: Advanced Trig, 2: Logs & Roots

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            // Bento Header Display Area
            DisplayArea(
                uiState = uiState,
                onAngleClick = { viewModel.onKeyInput(uiState.angleMode.name) },
                onHistoryClick = { showHistorySheet = true }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Bento Quick Action Cards Row (Graph Canvas Preview & Function Jump)
            BentoQuickWidgetsRow(
                expression = uiState.expression,
                onNavigateToGraphWithFunc = onNavigateToGraphWithFunc
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Function Category Selector Tabs (Trig / Advanced / Powers)
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            ) {
                SegmentedButton(
                    selected = selectedFuncCategory == 0,
                    onClick = { selectedFuncCategory = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    modifier = Modifier.testTag("tab_trig_std")
                ) {
                    Text("Trig & Basics", fontSize = 12.sp, maxLines = 1)
                }
                SegmentedButton(
                    selected = selectedFuncCategory == 1,
                    onClick = { selectedFuncCategory = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                    modifier = Modifier.testTag("tab_trig_adv")
                ) {
                    Text("Hyperbolic/Adv", fontSize = 12.sp, maxLines = 1)
                }
                SegmentedButton(
                    selected = selectedFuncCategory == 2,
                    onClick = { selectedFuncCategory = 2 },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                    modifier = Modifier.testTag("tab_logs_roots")
                ) {
                    Text("Powers/Constants", fontSize = 12.sp, maxLines = 1)
                }
            }

            // Memory & Quick Mode Control Bar
            MemoryControlBar(
                hasMemory = uiState.hasMemory,
                isShift = uiState.isShift,
                angleMode = uiState.angleMode,
                onKey = { viewModel.onKeyInput(it) }
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Dynamic Scientific Keypad Grid
            KeypadArea(
                selectedCategory = selectedFuncCategory,
                isShift = uiState.isShift,
                onKey = { viewModel.onKeyInput(it) },
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showHistorySheet) {
        HistoryModalSheet(
            historyList = historyList,
            onDismiss = { showHistorySheet = false },
            onSelectHistory = { item, isResult ->
                viewModel.useHistoryItem(item, isResult)
                showHistorySheet = false
            },
            onDeleteHistory = { viewModel.deleteHistoryItem(it) },
            onClearAll = { viewModel.clearAllHistory() },
            onToggleFavorite = { viewModel.toggleFavorite(it) }
        )
    }
}

@Composable
private fun DisplayArea(
    uiState: CalculatorUiState,
    onAngleClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .border(1.dp, BentoOutline.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(
            containerColor = BentoSurface
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Row: Status Badges & Action Buttons (Copy & History)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Angle Mode Badge
                    FilterChip(
                        selected = true,
                        onClick = onAngleClick,
                        label = { Text(uiState.angleMode.name, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BentoPrimaryBlue,
                            selectedLabelColor = BentoOnPrimaryBlue
                        ),
                        modifier = Modifier
                            .height(28.dp)
                            .testTag("angle_mode_chip")
                    )

                    // 2nd / Shift Badge
                    AnimatedVisibility(visible = uiState.isShift) {
                        Surface(
                            shape = CircleShape,
                            color = BentoRoseCard,
                            contentColor = BentoRoseText
                        ) {
                            Text(
                                "2nd",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Memory Active Badge
                    AnimatedVisibility(visible = uiState.hasMemory) {
                        Surface(
                            shape = CircleShape,
                            color = BentoLavenderCard,
                            contentColor = BentoLavenderText
                        ) {
                            Text(
                                "M",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Copy Button
                    IconButton(
                        onClick = {
                            val textToCopy = uiState.previewResult.ifEmpty { uiState.expression.ifEmpty { "0" } }
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Calculator Output", textToCopy))
                            Toast.makeText(context, "Copied: $textToCopy", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy result or expression",
                            tint = BentoPrimaryBlue
                        )
                    }

                    // History Button
                    IconButton(
                        onClick = onHistoryClick,
                        modifier = Modifier.testTag("history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = "Calculation History",
                            tint = BentoPrimaryBlue
                        )
                    }
                }
            }

            // Main Formula Text Display
            val exprScrollState = rememberScrollState()
            LaunchedEffect(uiState.expression) {
                exprScrollState.scrollTo(exprScrollState.maxValue)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.BottomEnd
            ) {
                Text(
                    text = uiState.expression.ifEmpty { "0" },
                    fontSize = if (uiState.expression.length > 18) 26.sp else 34.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = BentoOnSurfaceDark,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(exprScrollState)
                        .testTag("calc_expression_text")
                )
            }

            // Preview Result / Error Message Display
            if (uiState.isError && uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_error_text")
                )
            } else if (uiState.previewResult.isNotEmpty()) {
                Text(
                    text = "= ${uiState.previewResult}",
                    fontSize = 22.sp,
                    fontFamily = FontFamily.Monospace,
                    color = BentoPrimaryBlue,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_result_preview_text")
                )
            }
        }
    }
}

@Composable
private fun BentoQuickWidgetsRow(
    expression: String,
    onNavigateToGraphWithFunc: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Lavender Bento Card: Canvas Mini Plotter Card
        Card(
            modifier = Modifier
                .weight(1f)
                .height(58.dp)
                .border(1.dp, BentoLavenderBorder, RoundedCornerShape(16.dp))
                .clickable {
                    val funcToPlot = if (expression.contains("x")) expression else "sin(x)"
                    onNavigateToGraphWithFunc(funcToPlot)
                },
            colors = CardDefaults.cardColors(containerColor = BentoLavenderCard),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Graph Plotter",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = BentoLavenderText
                    )
                    Text(
                        "Canvas Visualizer",
                        fontSize = 10.sp,
                        color = BentoLavenderText.copy(alpha = 0.7f)
                    )
                }

                // Mini Live Canvas Sine Graph
                Canvas(modifier = Modifier.size(width = 44.dp, height = 28.dp)) {
                    val path = Path()
                    val w = size.width
                    val h = size.height
                    var first = true
                    for (xPx in 0..w.toInt()) {
                        val normX = (xPx.toFloat() / w) * 2.0 * Math.PI
                        val normY = Math.sin(normX)
                        val yPx = ((1.0 - normY) / 2.0 * h).toFloat()
                        if (first) {
                            path.moveTo(xPx.toFloat(), yPx)
                            first = false
                        } else {
                            path.lineTo(xPx.toFloat(), yPx)
                        }
                    }
                    drawPath(
                        path = path,
                        color = BentoLavenderText,
                        style = Stroke(width = 2.5f)
                    )
                }
            }
        }

        // Rose Bento Card: Function Quick Plot Action
        Card(
            modifier = Modifier
                .weight(1f)
                .height(58.dp)
                .border(1.dp, BentoRoseBorder, RoundedCornerShape(16.dp))
                .clickable {
                    onNavigateToGraphWithFunc("x^2 - 4")
                },
            colors = CardDefaults.cardColors(containerColor = BentoRoseCard),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Quick Functions",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = BentoRoseText
                    )
                    Text(
                        "x², sin, cos, tan",
                        fontSize = 10.sp,
                        color = BentoRoseText.copy(alpha = 0.7f)
                    )
                }

                Icon(
                    imageVector = Icons.Outlined.ShowChart,
                    contentDescription = "Plot Function",
                    tint = BentoRoseText,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun MemoryControlBar(
    hasMemory: Boolean,
    isShift: Boolean,
    angleMode: AngleMode,
    onKey: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        MemoryButton(label = "2nd", active = isShift) { onKey("2nd") }
        MemoryButton(label = "MC") { onKey("MC") }
        MemoryButton(label = "MR") { onKey("MR") }
        MemoryButton(label = "M+") { onKey("M+") }
        MemoryButton(label = "M-") { onKey("M-") }
        MemoryButton(label = "MS") { onKey("MS") }
    }
}

@Composable
private fun MemoryButton(
    label: String,
    active: Boolean = false,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.primary
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
        modifier = Modifier.height(34.dp)
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun KeypadArea(
    selectedCategory: Int,
    isShift: Boolean,
    onKey: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Dynamic Rows based on Category
        when (selectedCategory) {
            0 -> {
                // Trig & Basic Functions
                KeypadRow(listOf(if (isShift) "asin" else "sin", if (isShift) "acos" else "cos", if (isShift) "atan" else "tan", "(", ")", "AC"), onKey)
                KeypadRow(listOf(if (isShift) "e^x" else "ln", if (isShift) "10^x" else "log", if (isShift) "x²" else "√", "x^y", "π", "DEL"), onKey)
            }
            1 -> {
                // Hyperbolic & Advanced Trig
                KeypadRow(listOf("sinh", "cosh", "tanh", "sec", "csc", "cot"), onKey)
                KeypadRow(listOf("asinh", "acosh", "atanh", "abs", "!", "AC"), onKey)
            }
            2 -> {
                // Powers & Constants
                KeypadRow(listOf("x²", "x³", "x^y", "1/x", "∛", "AC"), onKey)
                KeypadRow(listOf("e", "π", "φ", "!", "%", "DEL"), onKey)
            }
        }

        // Standard Numbers & Arithmetic Keypad Grid
        KeypadRow(listOf("7", "8", "9", "÷", "DEL"), onKey, isNumeric = true)
        KeypadRow(listOf("4", "5", "6", "×", "%"), onKey, isNumeric = true)
        KeypadRow(listOf("1", "2", "3", "−", "("), onKey, isNumeric = true)
        KeypadRow(listOf("+/-", "0", ".", "+", ")"), onKey, isNumeric = true)

        // Equal Button full width
        Button(
            onClick = { onKey("=") },
            colors = ButtonDefaults.buttonColors(
                containerColor = BentoPrimaryBlue,
                contentColor = BentoOnPrimaryBlue
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("key_equals")
        ) {
            Text("=", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun KeypadRow(
    keys: List<String>,
    onKey: (String) -> Unit,
    isNumeric: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        keys.forEach { key ->
            CalcButton(
                label = key,
                onClick = { onKey(key) },
                modifier = Modifier.weight(1f),
                isNumeric = isNumeric
            )
        }
    }
}

@Composable
private fun CalcButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isNumeric: Boolean = false
) {
    val isOperator = label in listOf("+", "−", "×", "÷", "x^y", "^")
    val isAction = label in listOf("AC", "DEL")

    val containerColor = when {
        isAction -> BentoRoseCard
        isOperator -> BentoLavenderCard
        isNumeric && label in "0".."9" -> BentoSurface
        else -> BentoSurfaceVariant
    }

    val contentColor = when {
        isAction -> BentoRoseText
        isOperator -> BentoLavenderText
        isNumeric && label in "0".."9" -> BentoOnSurfaceDark
        else -> BentoPrimaryBlue
    }

    FilledTonalButton(
        onClick = onClick,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .height(48.dp)
            .border(0.5.dp, BentoOutline.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .testTag("key_$label")
    ) {
        Text(
            text = label,
            fontSize = if (label.length > 4) 11.sp else 16.sp,
            fontWeight = if (isOperator || isAction || label in "0".."9") FontWeight.Bold else FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryModalSheet(
    historyList: List<HistoryItem>,
    onDismiss: () -> Unit,
    onSelectHistory: (HistoryItem, Boolean) -> Unit,
    onDeleteHistory: (HistoryItem) -> Unit,
    onClearAll: () -> Unit,
    onToggleFavorite: (HistoryItem) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Calculation History",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                if (historyList.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Text("Clear All", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (historyList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No calculation history yet", color = MaterialTheme.colorScheme.outline)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(historyList, key = { it.id }) { item ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.expression,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.weight(1f)
                                    )

                                    IconButton(
                                        onClick = { onToggleFavorite(item) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (item.isFavorite) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                                            contentDescription = "Favorite",
                                            tint = if (item.isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                                        )
                                    }

                                    IconButton(
                                        onClick = { onDeleteHistory(item) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }

                                Text(
                                    text = "= ${item.result}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AssistChip(
                                        onClick = { onSelectHistory(item, false) },
                                        label = { Text("Use Formula") }
                                    )
                                    AssistChip(
                                        onClick = { onSelectHistory(item, true) },
                                        label = { Text("Use Result") }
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

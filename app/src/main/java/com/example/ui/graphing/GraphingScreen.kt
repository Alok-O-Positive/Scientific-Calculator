package com.example.ui.graphing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.math.MathEvaluator
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraphingScreen(
    viewModel: GraphingViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    val presets = listOf(
        "sin(x)",
        "cos(x)",
        "tan(x)",
        "x^2 - 4",
        "x^3 - 3*x",
        "exp(-x/2)*sin(5*x)",
        "1/x",
        "abs(x)"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Function Editors Section
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Functions & Plotter",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        TextButton(onClick = { viewModel.toggleTable(!uiState.showTable) }) {
                            Icon(Icons.Outlined.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (uiState.showTable) "Hide Table" else "View Table")
                        }
                    }

                    // Presets Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        items(presets) { preset ->
                            SuggestionChip(
                                onClick = { viewModel.applyPreset(preset) },
                                label = { Text(preset, fontSize = 11.sp, fontFamily = FontFamily.Monospace) }
                            )
                        }
                    }

                    // Function Inputs list
                    uiState.functions.forEach { func ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(
                                checked = func.isEnabled,
                                onCheckedChange = { viewModel.toggleFunctionEnabled(func.id) },
                                colors = CheckboxDefaults.colors(checkedColor = func.color)
                            )

                            Text(
                                text = "${func.name} =",
                                fontWeight = FontWeight.Bold,
                                color = func.color,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp
                            )

                            OutlinedTextField(
                                value = func.formula,
                                onValueChange = { viewModel.updateFunctionFormula(func.id, it) },
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("func_input_${func.id}")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Canvas Graph Display Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                InteractiveGraphCanvas(
                    uiState = uiState,
                    onPan = { dx, dy -> viewModel.pan(dx, dy) },
                    onTrace = { x -> viewModel.setTraceX(x) }
                )

                // Overlay Controls (Zoom In, Zoom Out, Reset, Trace Badge)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FloatingActionButton(
                        onClick = { viewModel.zoomIn() },
                        modifier = Modifier.size(40.dp),
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Zoom In")
                    }

                    FloatingActionButton(
                        onClick = { viewModel.zoomOut() },
                        modifier = Modifier.size(40.dp),
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Zoom Out")
                    }

                    FloatingActionButton(
                        onClick = { viewModel.resetView() },
                        modifier = Modifier.size(40.dp),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Icon(Icons.Default.CenterFocusStrong, contentDescription = "Reset View")
                    }
                }

                // Trace Inspector Card Overlay
                if (uiState.traceX != null) {
                    val x = uiState.traceX!!
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
                        ),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                "Trace: x = ${MathEvaluator.formatResult(x)}",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp
                            )
                            uiState.functions.filter { it.isEnabled }.forEach { func ->
                                val res = MathEvaluator.evaluate(func.formula, uiState.angleMode, x)
                                val yStr = res.fold(
                                    onSuccess = { MathEvaluator.formatResult(it) },
                                    onFailure = { "Undefined" }
                                )
                                Text(
                                    "${func.name} = $yStr",
                                    color = func.color,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Table view section if enabled
            if (uiState.showTable) {
                Spacer(modifier = Modifier.height(8.dp))
                FunctionValuesTable(uiState = uiState)
            }
        }
    }
}

@Composable
private fun InteractiveGraphCanvas(
    uiState: GraphingUiState,
    onPan: (Double, Double) -> Unit,
    onTrace: (Double?) -> Unit
) {
    val axisColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val textColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    if (zoom == 1.0f) {
                        val dxPercent = -pan.x / size.width
                        val dyPercent = pan.y / size.height
                        onPan(dxPercent.toDouble(), dyPercent.toDouble())
                    }
                }
            }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val position = event.changes.firstOrNull()?.position
                        if (position != null) {
                            val xFraction = position.x / size.width
                            val mathX = uiState.xMin + xFraction * (uiState.xMax - uiState.xMin)
                            onTrace(mathX)
                        }
                    }
                }
            }
            .testTag("graph_canvas")
    ) {
        val width = size.width
        val height = size.height

        val xMin = uiState.xMin
        val xMax = uiState.xMax
        val yMin = uiState.yMin
        val yMax = uiState.yMax

        val xRange = xMax - xMin
        val yRange = yMax - yMin

        fun toPxX(x: Double): Float = ((x - xMin) / xRange * width).toFloat()
        fun toPxY(y: Double): Float = (height - (y - yMin) / yRange * height).toFloat()

        // Draw Grid Lines
        val xStep = max(1.0, ((xRange / 10.0)).roundToInt().toDouble())
        val yStep = max(1.0, ((yRange / 10.0)).roundToInt().toDouble())

        var gx = (xMin / xStep).toInt() * xStep
        while (gx <= xMax) {
            val px = toPxX(gx)
            drawLine(
                color = gridColor,
                start = Offset(px, 0f),
                end = Offset(px, height),
                strokeWidth = 1f
            )
            gx += xStep
        }

        var gy = (yMin / yStep).toInt() * yStep
        while (gy <= yMax) {
            val py = toPxY(gy)
            drawLine(
                color = gridColor,
                start = Offset(0f, py),
                end = Offset(width, py),
                strokeWidth = 1f
            )
            gy += yStep
        }

        // Draw Axes X and Y
        val zeroX = toPxX(0.0)
        val zeroY = toPxY(0.0)

        // X-Axis
        if (zeroY in 0f..height) {
            drawLine(
                color = axisColor,
                start = Offset(0f, zeroY),
                end = Offset(width, zeroY),
                strokeWidth = 2f
            )
        }

        // Y-Axis
        if (zeroX in 0f..width) {
            drawLine(
                color = axisColor,
                start = Offset(zeroX, 0f),
                end = Offset(zeroX, height),
                strokeWidth = 2f
            )
        }

        // Draw Functions Curves
        uiState.functions.filter { it.isEnabled && it.formula.isNotBlank() }.forEach { func ->
            val path = Path()
            var isFirst = true
            val samples = width.toInt()
            for (i in 0..samples) {
                val px = i.toFloat()
                val mathX = xMin + (i.toDouble() / samples) * xRange
                val evalRes = MathEvaluator.evaluate(func.formula, uiState.angleMode, mathX)
                if (evalRes.isSuccess) {
                    val mathY = evalRes.getOrThrow()
                    if (!mathY.isNaN() && !mathY.isInfinite() && mathY in (yMin - yRange)..(yMax + yRange)) {
                        val py = toPxY(mathY)
                        if (isFirst) {
                            path.moveTo(px, py)
                            isFirst = false
                        } else {
                            path.lineTo(px, py)
                        }
                    } else {
                        isFirst = true
                    }
                } else {
                    isFirst = true
                }
            }
            drawPath(
                path = path,
                color = func.color,
                style = Stroke(width = 3.5f)
            )
        }

        // Trace vertical marker line
        if (uiState.traceX != null) {
            val txPx = toPxX(uiState.traceX)
            if (txPx in 0f..width) {
                drawLine(
                    color = Color.White.copy(alpha = 0.6f),
                    start = Offset(txPx, 0f),
                    end = Offset(txPx, height),
                    strokeWidth = 2f
                )
            }
        }
    }
}

@Composable
private fun FunctionValuesTable(uiState: GraphingUiState) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                "Value Table (x = -5.0 to 5.0)",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(4.dp))

            val activeFuncs = uiState.functions.filter { it.isEnabled && it.formula.isNotBlank() }
            if (activeFuncs.isEmpty()) {
                Text("Enable at least one function to view values", color = MaterialTheme.colorScheme.outline)
            } else {
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    // Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(4.dp)
                    ) {
                        Text("x", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontFamily = FontFamily.Monospace)
                        activeFuncs.forEach { f ->
                            Text(f.name, fontWeight = FontWeight.Bold, color = f.color, modifier = Modifier.weight(1f), fontFamily = FontFamily.Monospace)
                        }
                    }

                    // Rows
                    var x = -5.0
                    while (x <= 5.0) {
                        val currentX = x
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp, horizontal = 4.dp)
                        ) {
                            Text(MathEvaluator.formatResult(currentX), modifier = Modifier.weight(1f), fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                            activeFuncs.forEach { f ->
                                val res = MathEvaluator.evaluate(f.formula, uiState.angleMode, currentX)
                                val valStr = res.fold(
                                    onSuccess = { MathEvaluator.formatResult(it) },
                                    onFailure = { "Error" }
                                )
                                Text(valStr, modifier = Modifier.weight(1f), fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                            }
                        }
                        x += uiState.tableStep
                    }
                }
            }
        }
    }
}

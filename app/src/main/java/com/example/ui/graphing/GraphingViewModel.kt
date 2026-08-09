package com.example.ui.graphing

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.example.math.AngleMode
import com.example.math.MathEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class GraphFunction(
    val id: Int,
    val name: String, // e.g. "f(x)"
    val formula: String,
    val color: Color,
    val isEnabled: Boolean = true
)

data class GraphingUiState(
    val functions: List<GraphFunction> = listOf(
        GraphFunction(1, "f(x)", "sin(x)", Color(0xFF38BDF8), isEnabled = true),
        GraphFunction(2, "g(x)", "cos(2*x)", Color(0xFFF59E0B), isEnabled = false),
        GraphFunction(3, "h(x)", "0.2*x^2 - 3", Color(0xFF10B981), isEnabled = false)
    ),
    val xMin: Double = -10.0,
    val xMax: Double = 10.0,
    val yMin: Double = -10.0,
    val yMax: Double = 10.0,
    val angleMode: AngleMode = AngleMode.RAD, // Radians default for graphing
    val traceX: Double? = null,
    val showTable: Boolean = false,
    val tableStep: Double = 0.5
)

class GraphingViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GraphingUiState())
    val uiState: StateFlow<GraphingUiState> = _uiState.asStateFlow()

    fun updateFunctionFormula(id: Int, formula: String) {
        _uiState.update { state ->
            val updated = state.functions.map { func ->
                if (func.id == id) func.copy(formula = formula) else func
            }
            state.copy(functions = updated)
        }
    }

    fun toggleFunctionEnabled(id: Int) {
        _uiState.update { state ->
            val updated = state.functions.map { func ->
                if (func.id == id) func.copy(isEnabled = !func.isEnabled) else func
            }
            state.copy(functions = updated)
        }
    }

    fun applyPreset(presetFormula: String) {
        updateFunctionFormula(1, presetFormula)
        _uiState.update { state ->
            val updated = state.functions.mapIndexed { idx, func ->
                if (idx == 0) func.copy(isEnabled = true, formula = presetFormula) else func
            }
            state.copy(functions = updated)
        }
    }

    fun zoomIn() {
        _uiState.update { state ->
            val xRange = (state.xMax - state.xMin) * 0.75 / 2.0
            val yRange = (state.yMax - state.yMin) * 0.75 / 2.0
            val xCenter = (state.xMin + state.xMax) / 2.0
            val yCenter = (state.yMin + state.yMax) / 2.0
            state.copy(
                xMin = xCenter - xRange,
                xMax = xCenter + xRange,
                yMin = yCenter - yRange,
                yMax = yCenter + yRange
            )
        }
    }

    fun zoomOut() {
        _uiState.update { state ->
            val xRange = (state.xMax - state.xMin) * 1.33 / 2.0
            val yRange = (state.yMax - state.yMin) * 1.33 / 2.0
            val xCenter = (state.xMin + state.xMax) / 2.0
            val yCenter = (state.yMin + state.yMax) / 2.0
            state.copy(
                xMin = xCenter - xRange,
                xMax = xCenter + xRange,
                yMin = yCenter - yRange,
                yMax = yCenter + yRange
            )
        }
    }

    fun pan(dxPercent: Double, dyPercent: Double) {
        _uiState.update { state ->
            val xShift = (state.xMax - state.xMin) * dxPercent
            val yShift = (state.yMax - state.yMin) * dyPercent
            state.copy(
                xMin = state.xMin + xShift,
                xMax = state.xMax + xShift,
                yMin = state.yMin + yShift,
                yMax = state.yMax + yShift
            )
        }
    }

    fun resetView() {
        _uiState.update {
            it.copy(
                xMin = -10.0,
                xMax = 10.0,
                yMin = -10.0,
                yMax = 10.0,
                traceX = null
            )
        }
    }

    fun setTraceX(x: Double?) {
        _uiState.update { it.copy(traceX = x) }
    }

    fun toggleTable(show: Boolean) {
        _uiState.update { it.copy(showTable = show) }
    }

    fun setTableStep(step: Double) {
        _uiState.update { it.copy(tableStep = step) }
    }
}

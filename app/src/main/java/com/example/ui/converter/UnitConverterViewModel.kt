package com.example.ui.converter

import androidx.lifecycle.ViewModel
import com.example.data.ConversionUnit
import com.example.data.UnitCategory
import com.example.data.UnitConverterEngine
import com.example.math.MathEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class UnitConverterUiState(
    val category: UnitCategory = UnitCategory.LENGTH,
    val fromUnit: ConversionUnit = UnitConverterEngine.UNITS_MAP[UnitCategory.LENGTH]!![0],
    val toUnit: ConversionUnit = UnitConverterEngine.UNITS_MAP[UnitCategory.LENGTH]!![1],
    val inputValue: String = "1",
    val convertedResult: String = "1000",
    val formulaText: String = "1 km = 1000 m"
)

class UnitConverterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(UnitConverterUiState())
    val uiState: StateFlow<UnitConverterUiState> = _uiState.asStateFlow()

    init {
        recalculate()
    }

    fun selectCategory(cat: UnitCategory) {
        val units = UnitConverterEngine.UNITS_MAP[cat] ?: return
        val defaultFrom = units[0]
        val defaultTo = if (units.size > 1) units[1] else units[0]

        _uiState.update {
            it.copy(
                category = cat,
                fromUnit = defaultFrom,
                toUnit = defaultTo
            )
        }
        recalculate()
    }

    fun setFromUnit(unit: ConversionUnit) {
        _uiState.update { it.copy(fromUnit = unit) }
        recalculate()
    }

    fun setToUnit(unit: ConversionUnit) {
        _uiState.update { it.copy(toUnit = unit) }
        recalculate()
    }

    fun swapUnits() {
        _uiState.update {
            it.copy(
                fromUnit = it.toUnit,
                toUnit = it.fromUnit
            )
        }
        recalculate()
    }

    fun onInputValueChange(input: String) {
        val cleaned = input.filter { it.isDigit() || it == '.' || it == '-' }
        _uiState.update { it.copy(inputValue = cleaned) }
        recalculate()
    }

    private fun recalculate() {
        val state = _uiState.value
        val numericVal = state.inputValue.toDoubleOrNull() ?: 0.0
        val resultNum = UnitConverterEngine.convert(numericVal, state.fromUnit, state.toUnit)
        val resultStr = MathEvaluator.formatResult(resultNum)
        val formula = UnitConverterEngine.getFormula(state.fromUnit, state.toUnit)

        _uiState.update {
            it.copy(
                convertedResult = resultStr,
                formulaText = formula
            )
        }
    }
}

package com.example.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.calculator.CalculatorViewModel
import com.example.ui.calculator.ScientificCalculatorScreen
import com.example.ui.constants.ConstantsScreen
import com.example.ui.converter.UnitConverterViewModel
import com.example.ui.converter.UnitConverterScreen
import com.example.ui.graphing.GraphingViewModel
import com.example.ui.graphing.GraphingScreen

enum class AppDestination(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    CALCULATOR("Calculator", Icons.Filled.Calculate, Icons.Outlined.Calculate, "nav_calc"),
    GRAPHING("Graphing", Icons.Filled.ShowChart, Icons.Outlined.ShowChart, "nav_graph"),
    CONVERTER("Converter", Icons.Filled.SwapHoriz, Icons.Outlined.SwapHoriz, "nav_converter"),
    CONSTANTS("Constants", Icons.Filled.Functions, Icons.Outlined.Functions, "nav_constants")
}

@Composable
fun MainScreen() {
    var currentDestination by remember { mutableStateOf(AppDestination.CALCULATOR) }

    val calcViewModel: CalculatorViewModel = viewModel()
    val graphViewModel: GraphingViewModel = viewModel()
    val converterViewModel: UnitConverterViewModel = viewModel()

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppDestination.entries.forEach { destination ->
                    val isSelected = currentDestination == destination
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentDestination = destination },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                                contentDescription = destination.title
                            )
                        },
                        label = { Text(destination.title) },
                        modifier = Modifier.testTag(destination.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentDestination) {
                AppDestination.CALCULATOR -> {
                    ScientificCalculatorScreen(
                        viewModel = calcViewModel,
                        onNavigateToGraphWithFunc = { formula ->
                            graphViewModel.applyPreset(formula)
                            currentDestination = AppDestination.GRAPHING
                        }
                    )
                }
                AppDestination.GRAPHING -> {
                    GraphingScreen(viewModel = graphViewModel)
                }
                AppDestination.CONVERTER -> {
                    UnitConverterScreen(viewModel = converterViewModel)
                }
                AppDestination.CONSTANTS -> {
                    ConstantsScreen(
                        onUseInCalculator = { expr ->
                            calcViewModel.onKeyInput(expr)
                            currentDestination = AppDestination.CALCULATOR
                        }
                    )
                }
            }
        }
    }
}

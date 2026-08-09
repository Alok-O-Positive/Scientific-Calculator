package com.example.data

data class MathConstant(
    val name: String,
    val symbol: String,
    val expression: String,
    val value: String,
    val unit: String,
    val category: String,
    val description: String
)

object MathConstantsLibrary {
    val CONSTANTS = listOf(
        MathConstant("Pi", "π", "π", "3.141592653589793", "", "Mathematics", "Ratio of a circle's circumference to its diameter"),
        MathConstant("Euler's Number", "e", "e", "2.718281828459045", "", "Mathematics", "Base of the natural logarithm"),
        MathConstant("Golden Ratio", "φ", "φ", "1.618033988749895", "", "Mathematics", "Ratio (1 + √5)/2"),
        MathConstant("Speed of Light", "c", "299792458", "2.99792458e8", "m/s", "Physics", "Speed of light in vacuum"),
        MathConstant("Gravitational Constant", "G", "6.67430e-11", "6.67430e-11", "m³/(kg·s²)", "Physics", "Newtonian constant of gravitation"),
        MathConstant("Planck Constant", "h", "6.62607015e-34", "6.62607015e-34", "J·s", "Quantum Physics", "Quantum of electromagnetic action"),
        MathConstant("Reduced Planck Constant", "ℏ", "1.054571817e-34", "1.054571817e-34", "J·s", "Quantum Physics", "h / (2π)"),
        MathConstant("Elementary Charge", "e_c", "1.602176634e-19", "1.602176634e-19", "C", "Physics", "Electric charge carried by a single proton"),
        MathConstant("Avogadro Constant", "N_A", "6.02214076e23", "6.02214076e23", "mol⁻¹", "Chemistry", "Number of constituent particles in one mole"),
        MathConstant("Boltzmann Constant", "k_B", "1.380649e-23", "1.380649e-23", "J/K", "Thermodynamics", "Relates thermal energy to temperature"),
        MathConstant("Gas Constant", "R", "8.314462618", "8.314462618", "J/(mol·K)", "Thermodynamics", "Molar gas constant"),
        MathConstant("Electron Mass", "m_e", "9.1093837015e-31", "9.1093837015e-31", "kg", "Physics", "Rest mass of an electron"),
        MathConstant("Proton Mass", "m_p", "1.67262192369e-27", "1.67262192369e-27", "kg", "Physics", "Rest mass of a proton"),
        MathConstant("Vacuum Permittivity", "ε_0", "8.8541878128e-12", "8.8541878128e-12", "F/m", "Electromagnetism", "Electric constant"),
        MathConstant("Vacuum Permeability", "μ_0", "1.25663706212e-6", "1.25663706212e-6", "N/A²", "Electromagnetism", "Magnetic constant"),
        MathConstant("Standard Gravity", "g", "9.80665", "9.80665", "m/s²", "Earth Science", "Standard acceleration due to gravity on Earth")
    )
}

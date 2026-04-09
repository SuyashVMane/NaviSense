package com.example.navisense.navigation

/**
 * Represents all possible navigation instructions.
 */
sealed class NavigationStep {

    object Left : NavigationStep()
    object Right : NavigationStep()
    object Straight : NavigationStep()
    object Stop : NavigationStep()
}
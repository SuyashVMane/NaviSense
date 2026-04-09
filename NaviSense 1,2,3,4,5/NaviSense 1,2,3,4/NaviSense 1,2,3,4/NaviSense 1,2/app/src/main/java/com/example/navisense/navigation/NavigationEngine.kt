package com.example.navisense.navigation

import com.example.navisense.haptics.HapticEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class NavigationEngine(
    private val hapticEngine: HapticEngine,
    private val demoMode: Boolean = true
) {

    private val demoRoute = listOf(
        NavigationStep.Straight,
        NavigationStep.Left,
        NavigationStep.Straight,
        NavigationStep.Right,
        NavigationStep.Stop
    )

    fun startNavigation(): Flow<NavigationStep> = flow {

        val route = if (demoMode) demoRoute else emptyList()

        for (step in route) {
            emit(step)
            triggerHaptic(step)
            delay(2000)
        }
    }

    // ✅ STEP 6: Start navigation using spoken destination
    fun startNavigationTo(destination: String): Flow<NavigationStep> {
        println("Starting navigation to: $destination")
        return startNavigation()   // For now reuse demo navigation
    }

    private fun triggerHaptic(step: NavigationStep) {
        when(step) {
            NavigationStep.Left -> hapticEngine.triggerLeft()
            NavigationStep.Right -> hapticEngine.triggerRight()
            NavigationStep.Straight -> hapticEngine.triggerHazard() // reuse
            NavigationStep.Stop -> hapticEngine.triggerHazard()     // reuse
        }
    }
    }
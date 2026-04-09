package com.example.navisense.haptics

class HapticEngine(private val output: HapticOutput) {

    private var isHazardActive = false

    fun triggerLeft() {
        if (!isHazardActive) output.vibrateLeft()
    }

    fun triggerRight() {
        if (!isHazardActive) output.vibrateRight()
    }

    fun triggerHazard() {
        isHazardActive = true
        output.vibrateHazard()
        isHazardActive = false
    }
}
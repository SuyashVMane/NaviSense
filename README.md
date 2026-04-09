# 🚀 NaviSense

NaviSense is an assistive navigation prototype for visually impaired users that converts real-time traffic detection and navigation cues into intuitive **haptic feedback (vibration signals)** instead of continuous audio instructions.

Built for **Tech India Summit 2026 Hackathon**.

---

## 🎯 Problem

Traditional navigation systems rely heavily on audio guidance, which:
- Reduces environmental awareness
- Can be ineffective in noisy surroundings
- Distracts users in critical situations like crossing roads

---

## 💡 Solution

NaviSense replaces audio instructions with a **touch-based navigation system**:

- 📳 LEFT → Single long vibration  
- 📳 RIGHT → Double short vibration  
- ⚠️ HAZARD/STOP → Strong double vibration  

This allows users to navigate safely while staying aware of their surroundings.

---

## 🧠 Features

### 🔍 Real-Time Object Detection
- Detects vehicles using **CameraX + TensorFlow Lite**
- Identifies:
  - Cars
  - Buses
  - Trucks
  - Motorcycles
  - Bicycles
- Detects approaching hazards using bounding box growth

---

### 📳 Haptic Feedback System
- Converts navigation and hazard alerts into vibration patterns
- Priority system ensures hazard alerts override navigation

---

### 🧭 Navigation Simulation
- Simulates navigation (Left, Right, Straight, Stop)
- Uses Kotlin Flow for real-time updates
- Works in **Demo Mode** (no internet required)

---

### 🎤 Voice Input
- Uses Android SpeechRecognizer
- Allows hands-free destination input
- No audio output (only input)

---

### 🎨 Accessible UI
- High contrast interface (WCAG compliant)
- Large touch targets (≥48dp)
- Camera preview integrated

---

### ⚡ Performance Optimized
- GPU Delegate for faster ML inference
- Frame downscaling (300x300)
- Inference < 100ms
- Runs off UI thread using coroutines

---

## 🏗️ Tech Stack

- **Language:** Kotlin  
- **UI:** XML / Jetpack Compose  
- **ML:** TensorFlow Lite (MobileNet SSD)  
- **Camera:** CameraX  
- **Architecture:** MVVM  
- **Async:** Kotlin Coroutines + Flow  

---

## ⚙️ Prerequisites

Before running NaviSense, ensure you have the following:

### 💻 Software Requirements
- Android Studio (latest stable version recommended)
- Java JDK 17 or above
- Android SDK (API Level 26 or higher)
- Gradle (comes with Android Studio)

---

### 📱 Hardware Requirements
- Android smartphone (recommended over emulator)
- USB cable to connect phone to PC

---

### 📦 Device Requirements
- Android version 8.0 (API 26) or higher
- Camera support (required for object detection)
- Vibration motor (required for haptic feedback)
- Microphone (required for voice input)

---

### 🔓 Permissions Required
The app will request the following permissions:

- 📷 Camera → for real-time object detection  
- 🎤 Microphone → for voice input  
- 📳 Vibration → for haptic feedback  

Make sure to allow all permissions for proper functionality.

---

### ⚡ Recommended (Optional but Important)
- Use a **physical device** instead of emulator (camera + vibration may not work properly in emulator)
- Ensure good lighting for better object detection accuracy
- Keep internet ON (only needed if future APIs are added)

---

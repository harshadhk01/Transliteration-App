
MargSetu (मार्गसेतु) 🇮🇳

A Swadeshi solution to bridge the script barrier on Indian streets. Real-time transliteration of street signs from any script of Bharat into another.

📖 Table of Contents

The Problem
Our Solution
✨ Core Features
🛠️ Tech Stack & Architecture
📸 Screenshots
🚀 Getting Started
🔮 Future Scope
📄 License
🙏 Acknowledgments

🎯 The Problem

Bharat is a land of incredible linguistic diversity, with numerous languages and scripts flourishing together. However, this diversity can present a challenge. When traveling, a person from one part of the country may be unable to read signboards in another because they are written in an unfamiliar script. The goal is to transliterate (not translate) text from one Indian script to another, preserving the original language and pronunciation.
For example, a person from Andhra Pradesh should be able to read road signs in Gurumukhi (Punjabi) when visiting Punjab, or a pilgrim visiting Thiruvananthapuram from Manipur should be able to read the signs in Malayalam through a transliteration app.
This project is based on the problem statement #2S155 (Transliterations tool for street signs) by AICTE - Indian Knowledge Systems (IKS).

💡 Our Solution

MargSetu (meaning "Road Bridge") is an Android application designed to provide real-time transliteration of text, with a primary focus on street signs. Using the phone's camera, the app identifies text in one Indian script and overlays the transliterated version in the user's preferred script, making navigation and reading effortless across the country.

✨ Core Features

📷 Live Camera Transliteration: Point your camera at a sign and see the text transliterated in real-time using an Augmented Reality (AR) overlay.
⌨️ Manual Text Input: Type or paste text manually to get a quick transliteration between scripts.
🤖 On-Device OCR: Utilizes Google's ML Kit for fast and accurate Optical Character Recognition, supporting a wide range of Indic scripts.
🗣️ Text-to-Speech: Listen to the pronunciation of the transliterated text to ensure you're reading it correctly.
🌐 Hybrid Offline/Online Model: Core language pairs are available for offline use, ensuring functionality even in low-connectivity areas.
📖 History: Automatically saves your past transliterations for quick access and review.
🎨 Minimal UI: A clean, intuitive, and easy-to-use interface built with Jetpack Compose.

🛠️ Tech Stack & Architecture

This project is built using a modern Android development stack, focusing on scalability, maintainability, and performance.
Language: Kotlin
UI Toolkit: Jetpack Compose
Architecture: MVVM (Model-View-ViewModel)
Asynchronous Programming: Kotlin Coroutines
Camera: CameraX
OCR: Google ML Kit Text Recognition
Networking: Retrofit & Gson (for Bhashini API)
Database: Room for local history storage
Navigation: Jetpack Navigation Compose

📸 Screenshots

(Add your app's screenshots here after development)
Home Screen
Camera AR View
History Screen

🚀 Getting Started

To get a local copy up and running, follow these simple steps.

Prerequisites

Android Studio Iguana | 2023.2.1 or later
Android SDK 34 or later
A device or emulator running Android 7.0 (Nougat) or higher

Installation & Setup

Clone the repository
Bash
git clone https://github.com/your-username/MargSetu.git


Open in Android Studio
Open Android Studio and select File > Open.
Navigate to the cloned directory and open the project.
Set up API Keys
This project requires an API key from Bhashini for transliteration services.
Create a file named local.properties in the root directory of the project (if it doesn't exist).
Add your API key to the local.properties file. This file is ignored by Git to keep your key secure.
Properties
BHASHINI_API_KEY="YOUR_API_KEY_HERE"


Build and Run
Let Android Studio sync the Gradle files.
Click the Run button to build and install the app on your device or emulator.

🔮 Future Scope

Expand Language Support: Add more Indic script transliteration pairs.
Improve Offline Model: Develop a more robust, rule-based offline transliteration engine for more language pairs.
Enhance AR Accuracy: Improve the stability and alignment of the AR text overlay.
Batch Image Processing: Allow users to transliterate text from images in their gallery.
Accessibility Improvements: Enhance Text-to-Speech controls and add features for visually impaired users.

📄 License

This project is licensed under the MIT License. See the LICENSE file for more details.

🙏 Acknowledgments

This project is inspired by and developed for the problem statement provided by the All India Council for Technical Education (AICTE) under the Indian Knowledge Systems (IKS) theme.
Special thanks to the developers of the open-source libraries that made this project possible.


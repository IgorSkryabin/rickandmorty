# RickAndMorty
An Android application for browsing characters from the Rick and Morty universe. Users can search for characters, apply multiple filters, view detailed character information, and access cached data offline

<p>
<img src="assets/screenshot-main-page.jpg" alt="Main screen" width="300">
<img src="assets/screenshot_search.jpg" alt="Search characters" width="300">
<img src="assets/screenshot_character_info.jpg" alt="Character information" width="300">
</p>

## ✨ Features
* **Search & Multi-Criteria Filtering:** Display characters by name and selected parameters.
* **Detailed Character Profiles:** Shows detailed information about each character.
* **Offline Support:** Caches data locally so users can browse without an internet connection.

## Tech Stack
**Language:** Kotlin
**Architecture:** MVVM, SOLID, Clean architecture
**Acynchronous programming:** Coroutines, Flow (network connectivity monitoring)
**UI:** Jetpack Compose, Material Design 3
**Networking:** Retrofit
**Local Storage:** Room
**Dependency Injection:** Hilt

## Architecture
UI → ViewModel → UseCase → Repository → DataSource

## 🚀 Getting Started

### Prerequisites
* Android Studio Panda 4 (or newer)
* JDK 17+

### Installation
1. Clone the repository: `git clone https://github.com/IgorSkryabin/rickandmorty`
2. Open the project in **Android Studio**.
3. Sync Gradle and run the app on an emulator or physical device.

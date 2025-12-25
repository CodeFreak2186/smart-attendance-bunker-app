# 📚 Smart Attendance & Bunk Predictor

A modern Android application to track your class attendance, predict how many classes you can safely skip, and stay on top of your attendance goals.

## ✨ Features

- **📊 Attendance Tracking** - Log your attendance for each subject with ease
- **🔮 Bunk Prediction** - Calculate how many classes you can skip while maintaining your target attendance percentage
- **📈 Visual Analytics** - Beautiful charts to visualize your attendance trends
- **🔔 Smart Reminders** - Get notified before classes to mark attendance
- **💾 Data Backup** - Export/Import your data as JSON for backup
- **🌙 Material Design 3** - Modern UI with dynamic theming

## 🛠️ Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose with Material 3
- **Architecture:** MVVM with ViewModels
- **Database:** Room (SQLite)
- **Navigation:** Jetpack Navigation Compose
- **Background Tasks:** WorkManager
- **Charts:** Vico Charting Library
- **Preferences:** DataStore

## 📱 Requirements

- Android 8.0 (API 26) or higher
- Android Studio Hedgehog or newer

## 🚀 Getting Started

### Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/smart-attendance.git
cd smart-attendance
```

### Build the project

1. Open the project in Android Studio
2. Sync Gradle files
3. Run the app on an emulator or physical device

```bash
./gradlew assembleDebug
```

## 📦 Project Structure

```
app/
├── src/main/java/com/atb/smartattendance/
│   ├── data/           # Room database, DAOs, entities
│   ├── domain/         # Business logic & calculators
│   ├── ui/             # Compose screens & components
│   ├── worker/         # WorkManager for reminders
│   └── MainActivity.kt
├── src/main/res/       # Resources (drawables, themes, strings)
└── src/test/           # Unit tests
```

## 🧪 Testing

Run unit tests:
```bash
./gradlew test
```

Run instrumented tests:
```bash
./gradlew connectedAndroidTest
```

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the project
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

Made with ❤️ for students who want to optimize their attendance

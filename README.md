# 💊 NextPill: AI-Powered Medication Assistant

NextPill is a modern Android application designed to improve medication adherence using Artificial Intelligence. By leveraging **Google Gemini AI**, the app automates the setup of medication schedules and provides smart, context-aware reminders.

![Home Screen Representation](https://via.placeholder.com/800x400.png?text=NextPill+UI+Showcase)

## 🌟 Key Features

### 📷 AI Prescription Scanning
- **Gemini 1.5 Flash**: Snap a photo of any prescription. The AI automatically extracts:
  - Medicine Name & Dosage (e.g., "Paracetamol 500mg").
  - Frequency (Smart detection of Morning/Noon/Night).
  - Duration (Detects if the course is for 5 days, 10 days, or indefinite).

### 🛡️ Smart Adherence Logic
- **Safety Lock**: Prevents marking a dose as "Taken" more than 2 hours before the scheduled time.
- **Missed Threshold**: Automatically marks doses as "Missed" if the user is more than 4 hours late.
- **Dose-Based Progress**: Real-time adherence tracking calculated at the individual dose level for maximum accuracy and motivation.

### 📊 Comprehensive Tracking
- **Daily Streaks**: Encourages consistency with a gamified streak system.
- **Midnight Archive**: Automatically saves daily progress into a historical log and resets for a fresh start.
- **Course Completion**: Notifies the user when a medication course (e.g., 7-day antibiotics) is finished.

## 🛠️ Technical Stack
- **UI**: Jetpack Compose (Modern Declarative UI)
- **Language**: Kotlin
- **Database**: Room Persistence (SQLite)
- **AI**: Google Generative AI SDK (Gemini)
- **Reminders**: AlarmManager (Exact Alarm Clock API) & NotificationManager
- **Architecture**: MVVM (Model-View-ViewModel)

## 🚀 Getting Started
1. Clone the repository.
2. Create a `local.properties` file in the root directory.
3. Add your Gemini API Key: `GEMINI_API_KEY=your_key_here`.
4. Build and run on an Android device (API 26+).

---

Developed as a showcase for combining AI with Practical Healthcare Solutions. 🚀🩺

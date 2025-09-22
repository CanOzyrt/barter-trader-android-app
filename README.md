# Barter Trader Android App
- A community-driven mobile application that enables people in the same local area
  to exchange used goods without using money.
- Designed and developed a feature-rich Android application for peer-to-peer barter trading including user authentication,
  role-based access, exchange history tracking, and preference-based item listings.

* *Date Created*: 10 Sep 2023 - 20 Dec 2023 

## Authors
* Can Ozyurt - can894296@dal.ca
* Etienne Lafond - etienne.lafond@dal.ca
* Sam Finton - sam.finton@dal.ca

✨ Features
🔍 Detects local area dynamically (location-based exchanges).
🛍️ Categorization of goods (toys, clothes, electronics, furniture, etc.).
👥 Two distinct roles: Provider (offers goods) and Receiver (requests goods).
📦 Add goods with description, availability, and exchange preferences.
🔎 Search for goods by category, location, and availability.
🔔 Real-time notifications when preferred goods are available.
💬 Built-in chat/messaging for negotiations.
📊 Non-monetary valuation system showing the “worth” of exchanged goods.
⭐ User rating & reputation system.

🛠 Tech Stack
- Frontend / App: Android Studio, Kotlin/Java
- Backend & Auth: Firebase, FirebaseUI
- Testing: JUnit, Espresso
- Build: Gradle
- Collaboration: GitLab CI/CD, Agile iterations, Microsoft Teams

🚀 Getting Started
1️⃣ Prerequisites
- Android Studio Arctic Fox+
- JDK 11+
- Firebase project (configured in google-services.json)

2️⃣ Installation
# Clone repository
git clone https://github.com/CanOzyrt/barter-trader-android-app.git
cd barter-trader-android-app
# Open in Android Studio and sync Gradle

3️⃣ Run
Connect an Android device or start an emulator.
Press Run ▶️ in Android Studio.

📂 Project Structure
barter-trader-android-app/
 ├── README.md                 # Project documentation
 ├── build.gradle              # Top-level Gradle build script
 ├── gradle.properties         # Gradle configuration
 ├── gradlew / gradlew.bat     # Gradle wrapper scripts
 ├── local.defaults.properties # Local config defaults
 ├── settings.gradle           # Gradle settings
 ├── gradle/                   # Gradle wrapper files
 │
 └── app/                      # Android application module
     ├── build.gradle          # App-level Gradle build script
     ├── google-services.json  # Firebase configuration
     ├── proguard-rules.pro    # ProGuard rules
     └── src/
         ├── main/
         │   ├── AndroidManifest.xml
         │   ├── java/com/...  # App logic (Activities, ViewModels, Services)
         │   │   └── examples: LoginActivity, ChatActivity, MapsActivity
         │   └── res/          # Android resources
         │       ├── layout/   # XML layouts (UI screens & items)
         │       ├── drawable/ # Custom icons & shapes
         │       ├── values/   # Strings, colors, themes
         │       ├── menu/     # App menus
         │       └── xml/      # Config files (backup rules, etc.)
         │
         ├── test/             # Unit tests (JUnit)
         └── androidTest/      # Instrumented tests (Espresso)


📅 Development Process
- Agile methodology with 3 iterations.
Each iteration includes:
📝 User stories
🗂 Iteration planning
✅ Acceptance tests
🔄 Retrospective

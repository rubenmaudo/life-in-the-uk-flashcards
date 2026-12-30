# Life in the UK — Citizenship Flashcards (Android)

Native Kotlin + Jetpack Compose flashcard app for the **Life in the UK British Citizenship Test**, combining the **Gamified Study** light theme and **Night Focus** OLED dark theme.

## Features
- **357 unique, deduplicated questions** compiled from `lifeintheuktestweb.co.uk` Exams 1–17 + Official Handbook (3rd Ed.) syllabus supplements.
- **Adapted answer formats:** Single Choice (4 or 2 options), Multi-Select (2, 3, or 5 answers), True / False, and Yes / No — with option shuffling on every card.
- **Spaced-repetition mastery:** Retire cards automatically after **2x** or **3x** consecutive correct answers (configurable in the top bar); wrong answers reset streak to 0.
- **Per-card overrides:**
  - **★ Favorite:** Pin any question so it keeps repeating indefinitely.
  - **✓ Memorized:** Immediately retire a card (restorable anytime in the **Card Bank** tab).
- **Light & OLED Dark Mode:** Toggle between Gamified Study (Light) and Night Focus (Dark) directly in the top bar.
- **Automatic updates via GitHub Releases:**
  - Every push to `main` runs GitHub Actions to compile and publish a new `life-in-the-uk-flashcards.apk` release (`v1.0.<run>`).
  - The app includes a built-in **GitHub Releases updater** (Settings → Check for Updates → Download & Install APK), and also works seamlessly with **Obtainium**.

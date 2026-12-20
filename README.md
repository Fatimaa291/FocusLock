# FocusLock

**Study without distractions.** FocusLock is an Android app for university students who study on their phones. During a focus session it blocks the apps that pull you away, rewards you with points and streaks, and checks with an on-device machine learning model that you are really looking at study material.

Built with Java in Android Studio (Gradle, Groovy DSL) as a semester project.

---

## The problem

Most students now study on their phones: PDFs, slides, lecture videos. The same phone also holds Instagram, TikTok, Snapchat and WhatsApp, and one notification is enough to lose 30 minutes. Timers alone do not help, because nothing stops you from opening another app.

## The idea

Start a focus session, and the apps you chose are blocked until it ends. Finish sessions to grow a tree, build a streak (like Snapchat, but for studying) and earn points. Leave early and the tree withers and your streak resets.

---

## Screenshots

<table>
  <tr>
    <td align="center"><img src="screenshots/home.png" width="200"><br><b>Home</b><br>Streak and score</td>
    <td align="center"><img src="screenshots/timer.png" width="200"><br><b>Focus timer</b><br>A seedling that grows</td>
    <td align="center"><img src="screenshots/block.png" width="200"><br><b>Block screen</b><br>Shown when a blocked app opens</td>
  </tr>
  <tr>
    <td align="center"><img src="screenshots/proof.png" width="200"><br><b>Study Proof</b><br>On-device classifier</td>
    <td align="center"><img src="screenshots/badge.png" width="200"><br><b>Level and badges</b><br>Unlocked with points and streaks</td>
    <td align="center"><img src="screenshots/giveup.png" width="200"><br><b>Give Up</b><br>The tree withers, streak resets</td>
  </tr>
</table>

---

## Features

| Feature | What it does |
|---|---|
| **Focus timer** | Choose 1 to 180 minutes. The end time is saved, so the timer stays correct even if the app is closed. |
| **Focus tree** | A seedling grows into a tree as the session progresses. |
| **App blocking** | Selected apps (Instagram, Facebook, TikTok, Snapchat, YouTube, WhatsApp) are blocked while a session is running. |
| **Score** | 1 focus minute = 1 point. |
| **Streak** | Complete at least one session per day to add 1 to your streak. |
| **Give Up penalty** | Quitting a session asks for confirmation, then resets the streak to 0. |
| **Study Proof** | Take a photo of your book or notes. A trained image classifier checks it, and real study material earns 10 bonus points. |
| **Level and badges** | A new level every 50 points, plus badges such as First Session, 100 Points and 7 Day Streak. |

---

## How it works

### Blocking
An `AccessibilityService` (`BlockerService`) is notified whenever a new app window comes to the front. If a session is active and the app is on your block list, the phone is sent to the home screen and a block screen is shown. The service only reads the **package name** of the foreground app.

### Timer and streak
`TimerActivity` stores the session end time in `SharedPreferences`. When a session completes, the score is increased and the streak is updated by comparing today's date with the last completed day.

### Study Proof (machine learning)
- **Model:** MobileNetV2 with transfer learning, exported to TensorFlow Lite (LiteRT).
- **Classes:** `study` and `others`.
- **Dataset:** photos collected by me (books, notes, slides vs. blankets, walls, faces, empty desks and other everyday scenes).
- **Training:** Google Colab, with data augmentation (flip, rotation, zoom), then fine-tuning.
- **Validation accuracy:** about 75 percent.
- **Inference:** runs fully offline on the phone. A photo only earns bonus points when the model predicts `study` with at least 85 percent confidence. Both class probabilities are shown on screen so the result is transparent.

An early version of the model labelled almost everything as "study". It had learned the background and lighting rather than the books. I fixed this by adding more varied photos and re-training, which is a good example of why a classifier must be tested on images it has never seen.

---

## Tech stack

- Java, Android Studio, Gradle (Groovy DSL)
- AndroidX, Material Components, SplashScreen API
- `AccessibilityService` for blocking
- `SharedPreferences` for local data
- TensorFlow Lite (LiteRT) for on-device inference
- Google Colab, TensorFlow and Keras for model training

## Project structure

| File | Role |
|---|---|
| `MainActivity` | Home screen with streak, score and navigation |
| `TimerActivity` | Focus session, focus tree, give-up penalty |
| `AppSelectActivity` | Choose which apps to block, open accessibility settings |
| `BlockerService` | Accessibility service that detects blocked apps |
| `BlockActivity` | Screen shown when a blocked app is opened |
| `StudyProofActivity` | Camera, TFLite model, bonus points |
| `BadgesActivity` | Level and badges |

`app/src/main/assets` contains `model_unquant.tflite` and `labels.txt`.

---

## Run it yourself

1. Clone the repository and open it in Android Studio.
2. Let Gradle sync, then run on a real phone (Android 7.0 / API 24 or higher).
3. Open **Select Apps**, tick the apps to block and tap **Enable blocking permission**.
4. In Android settings go to **Accessibility > Installed apps > FocusLock** and turn it on. On some phones you first need **App info > Allow restricted settings**.
5. Start a session and open a blocked app.

After reinstalling the app, turn the accessibility switch off and on again.

## Privacy

- The accessibility service reads only which app is in the foreground. It does not read messages, passwords or screen content.
- All data (score, streak, settings) stays on the device.
- Study Proof photos are classified on the phone and are not uploaded or saved.

---

## Known limitations

- Accessibility can be switched off by the user, so FocusLock is a discipline tool, not a security tool.
- The classifier is about 75 percent accurate and can be fooled by similar-looking pictures.
- Study Proof can currently be repeated to collect bonus points.
- The streak follows the phone's clock.
- The block list is limited to a fixed set of popular apps.

## Future improvements

- **Friends and shared streaks:** add a friend code, and keep a streak only when both friends finish a session on the same day (Firebase Authentication and Firestore).
- **AI Study Coach:** enter a topic and available time, get a study plan with breaks, and answer 3 quiz questions after the session for extra points (Gemini through Firebase AI Logic).
- **Weekly report:** a bar chart of focus minutes per day.
- **Exam mode:** set an exam date, see a countdown and a daily target.
- **Daily limit for Study Proof** to prevent point farming.
- **Better model:** more training photos, more classes (for example handwritten notes, slides, textbooks) and a quantized model for faster inference.
- **Pick any installed app** to block, not just the fixed list.
- **Break-time rewards:** a short mini-game unlocked after a completed session.
- **Dark and light theme options** and a tablet layout.

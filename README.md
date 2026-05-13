# SIT305 D Task 10.1 - LLM-Enhanced Learning Assistant App

This project extends the previous Task 6.1D LLM-Enhanced Learning Assistant App. It keeps the original Java/XML Android app structure and adds Task 10.1 features for backend-supported History, Profile Sharing, and Upgrade/Purchase.

## Project Overview

The Android app is built with Java, XML layouts, AndroidX Navigation, ViewModel, LiveData, RecyclerView, Room, Retrofit, and Material Components. The backend is a Node.js/Express API connected to MongoDB Atlas through Mongoose.

The project is arranged as:

```text
.
├── app/                 Android app source
├── backend/             Express + MongoDB backend
├── build.gradle         Android root Gradle file
├── settings.gradle      Android project settings
└── README.md
```

## Features

- Existing Task 6.1D login, registration, interest selection, dashboard, generated quiz, results, and mock LLM learning support.
- Profile Page showing backend profile statistics.
- History Page showing MongoDB-backed learning history records.
- Share Profile flow using a backend-generated public profile URL, QR code generation, and Android native Sharesheet.
- Upgrade Account Page with Starter, Intermediate, and Advanced plans.
- Test-mode purchase flow backed by `POST /api/purchase` and MongoDB plan updates.
- Loading, success, empty, retry, and error states for backend-driven screens.
- Public profile sharing only exposes non-sensitive public stats.

## Tech Stack

Android:

- Java
- XML layouts
- AndroidX Navigation Component
- ViewModel + LiveData
- RecyclerView
- Room
- Retrofit + Gson
- OkHttp logging interceptor
- ZXing QR code generation
- FileProvider for safe temporary QR image sharing

Backend:

- Node.js
- Express
- MongoDB Atlas
- Mongoose
- dotenv
- CORS
- Morgan logging

## Backend Setup

```bash
cd backend
npm install
cp .env.example .env
npm run dev
```

Set `backend/.env` before running:

```env
PORT=3000
MONGODB_URI=mongodb+srv://<username>:<password>@<cluster-host>/<database-name>?retryWrites=true&w=majority
PUBLIC_BASE_URL=http://10.0.2.2:3000
CORS_ORIGIN=*
```

Use `PUBLIC_BASE_URL=http://10.0.2.2:3000` for Android Emulator demos. Use a deployed backend URL, ngrok URL, or your computer's LAN IP for real-device demos.

Do not commit `backend/.env`.

## Android Setup

1. Open this project folder in Android Studio, the folder containing `settings.gradle`, `app/`, and `backend/`.
2. Allow Gradle Sync to finish.
3. Use an emulator or Android device.
4. Start the backend before testing backend-driven screens.
5. Run the `app` configuration.

The emulator backend URL is configured in `gradle.properties`:

```properties
BACKEND_BASE_URL=http://10.0.2.2:3000/
```

For a physical device, replace it with a deployed URL or your Mac's local network URL, then rebuild the app.

## Demo Credentials

- Username: `student`
- Password: `student123`

## API Endpoints

- `GET /api/health`
- `POST /api/history`
- `GET /api/history/:userId`
- `GET /api/profile/:userId`
- `POST /api/share-profile`
- `GET /api/public-profile/:shareToken`
- `POST /api/purchase`

Example purchase request:

```json
{
  "userId": "student",
  "planName": "Advanced",
  "username": "student",
  "email": "student@example.com"
}
```

Example share request:

```json
{
  "userId": "student",
  "username": "student"
}
```

The public profile response only returns safe public data, such as username, question totals, correct/incorrect counts, learning progress, streak, and current plan.

## Demo Flow

1. Start the backend with `npm run dev`.
2. Run the Android app on the emulator.
3. Log in with `student / student123`.
4. Show the original Dashboard, recommended lessons, mock LLM summary, study plan retry, quiz, and results.
5. Complete a quiz so history records are posted to MongoDB.
6. Open History and expand one record to show question, LLM answer, selected answer, correct answer, correctness, and created time.
7. Open Profile and show backend-loaded stats.
8. Tap Prepare Share Profile, show the QR bottom sheet, share link, share QR image, and open the public profile URL.
9. Open Upgrade Account, choose Intermediate or Advanced, and show the plan update success.
10. Return to Profile and show the updated current plan.

## Limitations

- The LLM responses remain mocked from Task 6.1D.
- Upgrade/Purchase is an academic test-mode flow. It updates MongoDB account plan status but does not process real card payments.
- Local emulator URLs use `10.0.2.2`; real devices require a deployed URL, ngrok URL, or LAN IP.
- Public profile URLs are JSON API responses, not a styled public web page.
- MongoDB Atlas credentials must be configured locally in `.env`.


# Task 6.1D - LLM-Enhanced Learning Assistant App

An Android Studio project for a university assignment that demonstrates a student-focused learning assistant using Java, XML layouts, dummy backend-style repositories, and mock LLM learning utilities.

## Features

- Login screen with dummy authentication and validation
- Registration screen with input validation
- Interests selection flow with multi-select support
- Dashboard with recommended lessons and learning history
- Generated quiz with three multiple-choice questions
- Results screen with score summary and answer review
- LLM-style learning utilities integrated into the learning flow:
  - Summarize a lesson
  - Suggest a 7-day study plan
  - Generate a hint for a quiz question
  - Explain why an answer was correct or incorrect
- Prompt, response, loading, error, and retry states are displayed in the UI

## Tech Stack

- Java
- XML layouts
- AndroidX Navigation Component
- RecyclerView
- ViewModel + LiveData
- Repository/service abstraction
- Mock LLM service with delayed callback responses

## Project Structure

```text
app/src/main/java/com/example/task61d/
├── data/
│   ├── local/
│   ├── model/
│   ├── repository/
│   └── service/
├── ui/
│   ├── auth/
│   ├── common/
│   ├── dashboard/
│   ├── quiz/
│   ├── results/
│   ├── viewmodel/
│   └── MainActivity.java
└── util/
```

## Demo Credentials

- Username: `student`
- Password: `student123`

## User Flow

1. Login -> Dashboard
2. Need an Account? -> Registration -> Interests -> Dashboard
3. Dashboard -> Generated Quiz -> Results -> Dashboard

## Mock LLM Notes

The app uses `LlmRepository` and `MockLlmService` to simulate a backend-integrated LLM workflow. Responses are asynchronous and support:

- loading state
- successful response display
- failure state
- retry action

The 7-day study plan intentionally fails on the first attempt so retry handling is easy to demonstrate during marking.

## How to Run

1. Open Android Studio.
2. Select `Open` and choose the `Task6_1D_LearningAssistant` folder.
3. Allow Gradle Sync to complete.
4. If prompted for an Android SDK, use API level 34.
5. Run the `app` configuration on an emulator or Android device.

## Suggested Demo Path

1. Log in with the demo account.
2. On the dashboard, tap `Summarize This Lesson`.
3. Tap `Suggest 7-Day Study Plan` and show the failure state, then tap `Retry`.
4. Start the quiz and answer the questions.
5. Tap `Generate Hint for Question 1`.
6. Submit the quiz and open the explanation on the results screen.

## Notes

- The backend is mocked for assignment purposes.
- The architecture is designed so the mock services can be replaced later with real API calls.
- The codebase is intentionally beginner-friendly while still using clean separation of concerns.

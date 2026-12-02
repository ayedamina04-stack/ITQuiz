# ITQuiz – Android Quiz Application

An interactive Android application designed to help users test and improve their IT knowledge through quizzes organized by category.

## About the Project

ITQuiz is a native Android application developed using **Java and XML**. It provides users with a simple and interactive learning experience through multiple-choice questions covering different areas of Information Technology.

The application includes user authentication, category-based quizzes, instant answer feedback, score tracking, and profile management.

## Features

- **User Authentication:** Sign up and log in using email and password.
- **Category Selection:** Choose from five IT categories.
- **Interactive Quizzes:** Answer multiple-choice questions.
- **Instant Feedback:** Visual feedback for correct and incorrect answers.
- **Question History:** Avoid repeating questions until all questions in a category have been answered.
- **Score Tracking:** Calculate and save quiz results.
- **Profile Management:** Update personal information and profile picture.
- **Quiz Statistics:** View personal quiz performance.

## Quiz Categories

- Programming
- Databases
- Networks
- Cybersecurity
- Web Development

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application development |
| XML | User interface design |
| SQLite | Local database management |
| Android Studio | Development environment |
| Git & GitHub | Version control |

## Application Architecture

The application follows a multi-activity Android architecture:

- Login and Registration
- Home Screen
- Category Selection
- Quiz Screen
- Results Screen
- User Profile
- Profile Editing

SQLite is used to manage users, questions, quiz results, and answered-question history.

## Project Structure

```text
ITQuiz/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/webdev/itquiz/
│           │   ├── Accueil.java
│           │   ├── Connexion.java
│           │   ├── Signup.java
│           │   ├── CategoriesActivity.java
│           │   ├── QuizActivity.java
│           │   ├── ResultsActivity.java
│           │   ├── ProfileActivity.java
│           │   ├── EditProfileActivity.java
│           │   └── DatabaseHelper.java
│           ├── res/
│           │   └── layout/
│           └── AndroidManifest.xml
└── README.md
```

## Getting Started

1. Clone the repository:

```bash
git clone https://github.com/ayedamina04-stack/ITQuiz.git
```

2. Open the project in Android Studio.
3. Allow Gradle to synchronize.
4. Run the application on an Android emulator or physical device.

## Learning Objectives

This project helped me practice and develop skills in:

- Native Android development with Java.
- Designing interfaces using XML.
- Database operations with SQLite.
- User authentication and password security.
- Activity navigation and data transfer.
- Application state and quiz logic.
- Version control using Git and GitHub.

## Author

**Amina Ayed**

Computer Science / Business Intelligence Student  
Interested in Software Development, Data Engineering, and Intelligent Applications.

GitHub: [@ayedamina04-stack](https://github.com/ayedamina04-stack)

---

*Developed as an academic project to explore native Android application development.*

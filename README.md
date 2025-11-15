Quiz Management System

The Quiz Management System is built using Java AWT/Swing for the user interface and MySQL as the backend database, built entirely in the NetBeans IDE. The system provides a seamless platform for conducting quizzes, managing questions, and tracking student performance through a user-friendly and visually enhanced UI.

Student Module

Secure login for students

Subject dashboard with all available quiz subjects

Take quizzes with MCQ-based questions

Auto-evaluated score displayed after quiz completion

Color-coded results (green for pass, red for fail)

View past results

Submit feedback after each quiz

 Admin Module

Admin login authentication

Dashboard with all subjects

Add, edit, and delete quiz questions

Manage subjects

View all student results

Color-coded performance for quick evaluation

Maintain a clean question bank linked to MySQL

Technologies Used

Java AWT & Swing – GUI Design

MySQL – Database storage

JDBC – Database connectivity

NetBeans IDE – Development environment

📂 Project Structure
QuizManagementSystem/
│
├── src/
│   ├── db/
│   │   └── DatabaseConnection.java
│   ├── ui/
│   │   ├── StudentLoginFrame.java
│   │   ├── StudentSubjectDashboard.java
│   │   ├── StudentQuizFrame.java
│   │   ├── StudentResultFrame.java
│   │   ├── AdminDashboardFrame.java
│   │   ├── QuestionManagerFrame.java
│   │   ├── AdminResultsFrame.java
│   │   └── FeedbackFrame.java
│   └── models/
│       ├── Question.java
│       ├── Student.java
│       └── Attempt.java
│
└── lib/
    └── mysql-connector-j-8.x.x.jar

Database

The MySQL database includes:

students – student login credentials

questions – MCQ questions for all subjects

attempts – quiz results

feedback – student feedback

How to Run

Import the project into NetBeans

Add the MySQL Connector JAR to the project libraries

Create the database using the provided SQL scripts

Update DB credentials in DatabaseConnection.java

Run the project

<div align="center">

# 🖥️ Java Lab Management System

### A Console-Based Java Application for Managing Java Programming Labs

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-07405E?style=for-the-badge&logo=sqlite&logoColor=white)
![Eclipse](https://img.shields.io/badge/Eclipse-2C2255?style=for-the-badge&logo=eclipse&logoColor=white)
![Status](https://img.shields.io/badge/Status-Complete-brightgreen?style=for-the-badge)

![Profile Views](https://komarev.com/ghpvc/?username=YOUR_GITHUB_USERNAME&label=Repository%20Views&color=0e75b6&style=for-the-badge)

</div>

---

## 📖 About The Project

**Java Lab Management System** is a terminal-based Java application built as a group academic project. It helps Java lab instructors manage their entire lab workflow — student records, attendance, practical submissions, and marks — all from a simple terminal menu.

No Excel sheets. No paper registers. No external database installation needed.

> 💡 Built to solve a **real problem** — managing 30 to 60 students across multiple lab sessions manually is time-consuming and error-prone. This system automates it completely.

---

## 👨‍💻 Team Members

| # | Member | Module |
|---|--------|--------|
| 1 | Member 1 | Database Setup + Main Menu |
| 2 | Member 2 | Student Management |
| 3 | Member 3 | Attendance Module |
| 4 | Member 4 | Practical Tracker |
| 5 | Member 5 | Marks, Grades & Reports |

> 🎓 Guided by: **Mr. Ram Babu Buri** | Subject: Java Programming Lab

---

## 🛠️ Tech Stack

| Technology | Purpose |
|------------|---------|
| ☕ Core Java | Application logic |
| 🗄️ SQLite | Database (zero installation) |
| 🔌 JDBC | Java-Database connectivity |
| 🖥️ Eclipse IDE | Development environment |
| 📦 sqlite-jdbc-3.51.3.0.jar | SQLite driver |

---

## ✨ Features

<details>
<summary>👤 <b>Student Management</b></summary>
<br>

- ➕ Add new students (roll no, name, class, email)
- 📋 View all students in a table
- 🔍 Search student by roll number
- ✏️ Update student details
- 🗑️ Delete student (auto removes attendance + marks)

</details>

<details>
<summary>📅 <b>Attendance Manager</b></summary>
<br>

- ✅ Mark attendance session-wise (P / A)
- 📆 Mark for today or any custom date
- 👁️ View attendance by date
- 📊 View attendance history of one student
- ⚠️ Auto-detect defaulters below 75%
- 🔧 Edit wrong attendance entries

</details>

<details>
<summary>🧪 <b>Practical Tracker</b></summary>
<br>

- ➕ Add practicals with title, max marks, date
- 📋 View all practicals
- ✅ Mark who submitted each practical
- ❌ View pending submissions instantly
- 📊 View full submission status per student

</details>

<details>
<summary>📝 <b>Marks & Grades</b></summary>
<br>

- 🖊️ Enter marks practical-wise per student
- 📊 View marks with auto-calculated grade
- 🏆 View class performance ranked 1st to last
- 🥇 Top performers list

</details>

<details>
<summary>📄 <b>Reports</b></summary>
<br>

- 📋 Full report card (attendance + marks combined)
- 📊 Class performance summary
- 🏆 Top performers
- ⚠️ Combined defaulters report
- 💾 Export report to `.txt` file

</details>

---

## 🎓 Grading System

| Percentage | Grade | Remark |
|------------|-------|--------|
| 90% and above | **O** | Outstanding |
| 75% – 89% | **A** | Excellent |
| 60% – 74% | **B** | Good |
| 50% – 59% | **C** | Average |
| 40% – 49% | **D** | Below Average |
| Below 40% | **F** | Fail |

---

## 📁 Project Structure

```
JavaLabSystem/
│
├── src/
│   ├── Main.java                 ← Entry point + main menu
│   ├── DBConnection.java         ← SQLite database connection
│   ├── StudentManager.java       ← Student management module
│   ├── AttendanceManager.java    ← Attendance module
│   ├── PracticalManager.java     ← Practical tracker module
│   └── MarksManager.java         ← Marks, grades and reports
│
├── lib/
│   └── sqlite-jdbc.jar           ← Add this to Eclipse build path
│
└── java_lab.db                   ← Auto-created on first run
```

---

## 🚀 How to Run

### Prerequisites
- ✅ Java JDK 8 or above
- ✅ Eclipse IDE for Java Developers
- ✅ [sqlite-jdbc-3.51.3.0.jar](https://github.com/xerial/sqlite-jdbc/releases)

### Steps

```
1. Open Eclipse → File → New → Java Project → Name: JavaLabSystem

2. Copy all 6 .java files into the src/ folder

3. Create a lib/ folder in the project
   Right click project → New → Folder → lib

4. Add sqlite-jdbc.jar to build path
   Right click sqlite-jdbc.jar → Build Path → Add to Build Path

5. Right click Main.java → Run As → Java Application

6. Database (java_lab.db) will be auto-created on first run ✅
```

---

## 💡 Benefits

```
✅  No paper registers or Excel sheets needed
✅  Zero database installation — SQLite is fully automatic
✅  Instant defaulters list — no manual calculation
✅  Auto grade calculation — O / A / B / C / D / F
✅  Export student reports to .txt files
✅  Data is permanently saved — available every session
✅  Simple numbered menus — no technical knowledge needed
✅  Divided into modules — every team member contributed equally
```

---

## 🎯 Importance of This Project

- Solves a **real problem** faced by sir every semester — tracking 30–60 students manually across multiple lab sessions
- Demonstrates practical use of **Core Java** — classes, methods, loops, exception handling, Scanner
- Shows **JDBC** in action — how Java connects and communicates with a real database
- Teaches **collaborative development** — building a multi-module application as a team
- Produces a **working, usable tool** — not just a theoretical assignment

---

## 🔮 Future Aspects

### 🔧 Short-Term
- [ ] Login system with password protection
- [ ] Bulk student import from `.csv` file
- [ ] Manage multiple classes separately
- [ ] Better input validation

### 🖥️ Medium-Term
- [ ] GUI version using Java Swing
- [ ] PDF report generation using iText library
- [ ] Email reports to students automatically

### 🌐 Long-Term
- [ ] Web-based version using Spring Boot
- [ ] Student portal — students can check their own records
- [ ] Host on college server for network access
- [ ] Mobile app for marking attendance from phone
- [ ] Analytics dashboard showing semester-wise performance trends

---

## ⚠️ Current Limitations

- Runs only on the computer where it is installed
- No login or password protection (yet)
- Terminal only — no graphical interface
- One class managed at a time

---

## 📌 Conclusion

Java Lab Management System is a simple yet practical application that directly addresses a real need in the academic environment. It replaces manual registers with a fast, organized, and automated system — saving the instructor's time while giving accurate and instant information about student performance.

This project gave our entire team hands-on experience with **Java programming**, **JDBC database connectivity**, and **collaborative software development** — all of which are essential skills for a software engineering career.

---

<div align="center">

**⭐ If you found this project useful, give it a star!**

*Project Submitted for Java Programming Lab | Academic Year 2025–2026*

</div>

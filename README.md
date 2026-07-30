# Hospital Management System 🏥 

A desktop-based **Hospital Management System (HMS)** developed as a **B.Tech Artificial Intelligence & Machine Learning Mini Project** at **Aditya University**. The application streamlines hospital operations by managing patient records, bed allocation, pharmacy inventory, and report generation through an intuitive Java Swing interface integrated with a MySQL database.

---

## 📖 Overview

The Hospital Management System is designed to reduce manual effort and improve the efficiency of managing essential hospital operations. It provides a centralized platform for handling patient information, bed occupancy, medicine inventory, and data reporting while ensuring data consistency through a relational database.

The application follows a layered architecture, separating the user interface, business logic, data access, and database layers for better maintainability and scalability.

---

## ✨ Key Features

- 👨‍⚕️ Patient Management
  - Add, view, and delete patient records
  - Track admission status

- 🛏️ Bed Management
  - Allocate available beds
  - Patient discharge
  - Real-time bed occupancy tracking

- 💊 Pharmacy Management
  - Manage medicine inventory
  - Automatic medicine expiry detection
  - Stock quantity management

- 📊 Dashboard
  - Total patients
  - Available beds
  - Medicine stock
  - Expired medicines

- 📁 Reports
  - Export Patients Report (CSV)
  - Export Bed Report (CSV)
  - Export Medicine Report (CSV)

- 🌙 Modern Interface
  - Dark & Light Theme
  - User-friendly Java Swing GUI

---

## 🛠️ Tech Stack

### Programming Language
- Java

### GUI Framework
- Java Swing

### Database
- MySQL

### Database Connectivity
- JDBC

### IDE
- Visual Studio Code

### Version Control
- Git & GitHub

---

## 🏗️ System Architecture

```text
Java Swing GUI
        │
Business Logic
        │
HospitalDAO
        │
JDBC
        │
MySQL Database
```

The application follows a layered architecture that separates presentation, business logic, data access, and database operations for better maintainability.

---

## 🗄️ Database Design

The project uses a MySQL database named **hospital_db** with three core tables:

- **patients** – Stores patient information
- **beds** – Tracks bed occupancy status
- **medicines** – Manages pharmacy inventory

The database is designed with primary keys, constraints, and structured relationships to maintain data integrity.

---

## 📸 Application Screenshots

- Dashboard
- <img width="1919" height="1092" alt="Screenshot 2026-07-30 204001" src="https://github.com/user-attachments/assets/8a1454c8-73db-4098-bb28-649e0e59620c" />
<img width="1919" height="1089" alt="Screenshot 2026-07-30 204410" src="https://github.com/user-attachments/assets/939c12bd-8a33-47fa-8962-df1449f5ef55" />

- Patient Management
- <img width="1919" height="1091" alt="Screenshot 2026-07-30 204157" src="https://github.com/user-attachments/assets/432462fa-1bae-46df-ac5a-eb698d1b53e7" />

- Bed Management
- <img width="1919" height="1094" alt="Screenshot 2026-07-30 204211" src="https://github.com/user-attachments/assets/00aeb27d-3fa0-4976-bb58-e6beb35453c0" />

- Pharmacy Management
- <img width="1918" height="1092" alt="Screenshot 2026-07-30 204339" src="https://github.com/user-attachments/assets/120c8769-c22e-41ce-8436-555f19da086f" />

- Reports Module & CSV Export
<img width="1919" height="1093" alt="image" src="https://github.com/user-attachments/assets/1a05788f-dfb6-419e-ac02-82254ff7dae3" />

- About
<img width="1919" height="1093" alt="Screenshot 2026-07-30 204358" src="https://github.com/user-attachments/assets/4b69794b-8b79-4e75-9bd0-62df7c50ed0d" />

---

## 🚀 Getting Started

### Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/Hospital-Management-System.git
```

### Navigate to the Project

```bash
cd Hospital-Management-System
```

### Configure the Database

- Install MySQL
- Create the `hospital_db` database
- Execute the SQL setup script included in the repository

### Run the Application

Compile and execute the Java application using your preferred IDE or Java compiler.

---

## 📚 Learning Outcomes

This project strengthened our understanding of:

- Object-Oriented Programming (OOP)
- Java Swing GUI Development
- JDBC Database Connectivity
- MySQL Database Design
- SQL Queries
- CRUD Operations
- Layered Software Architecture
- Team Collaboration

---

## 👥 Development Team

This project was developed by a team of **4 members** as part of the **B.Tech Mini Project**.

**Role:** Team Leader

As the Team Leader, I coordinated project planning, task management, system integration, and final project delivery while contributing to the overall development of the application.

---

## 📄 Documentation

This repository also includes:

- 📘 Final Project Report
- 📊 Project Presentation (PPT)

These documents provide detailed information about the project architecture, database design, implementation, testing, and results.

---

## 👨‍💻 Author

**Sriram Pinninti**

- GitHub: https://github.com/SP-1512
- LinkedIn: https://www.linkedin.com/in/sriram-pinninti/

---

⭐ If you found this project interesting, consider giving it a star.

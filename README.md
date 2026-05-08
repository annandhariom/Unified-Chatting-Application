# Unified Chatting Application 💬

> **🌐 View the Full Project Report & Overview:** > Read the complete project breakdown, view the team structure, and access the official project report on the [Project Website](https://annandhariom.wixsite.com/annandhariom/about-5).

## 📌 About the Project
The Unified Chatting Application is a robust, multi-threaded chat platform designed to handle simultaneous communication between multiple users. Built as a college project, the application ensures high concurrency without crashing or dropping messages, even during heavy traffic. 

Users can seamlessly switch between broadcasting messages to a global group or opening dedicated private channels with individual peers. The system was designed with a focus on stability, low-latency communication, and thread safety.

## ✨ Key Features
* **Global Group Chat:** Broadcast messages to all connected users in real-time.
* **Private Messaging (1-to-1):** Direct, isolated communication channels between individual users.
* **High Concurrency:** Handles multiple simultaneous typing and sending events without UI freezing or server overload.
* **Cross-Platform Compatibility:** Runs smoothly on any machine supporting the Java Runtime Environment (JRE).

## 🛠️ Technical Stack & Architecture
* **Language:** Java
* **Network & I/O:** `java.net.ServerSocket` and custom string-based communication protocols.
* **Concurrency:** Advanced multi-threading to handle individual client connections concurrently without blocking the main server thread.
* **Architecture:** Client-Server Model.

## 👨‍💻 Team Structure
This project was developed collaboratively by:
* **Hariom Anand** – Lead Backend Developer (Server Architecture & Multi-threading)
* **Yatharth** – Frontend Developer (Client UI & Interactions)
* **Aditya** – Quality Assurance (Concurrency Testing & Debugging)

## 🚀 How to Run Locally

### Prerequisites
* Java Development Kit (JDK) 8 or higher installed on your machine.

### Installation & Execution
1. **Clone the repository:**
   ```bash
   git clone [https://github.com/annandhariom/unified-chatting-application.git](https://github.com/annandhariom/unified-chatting-application.git)
   cd unified-chatting-application

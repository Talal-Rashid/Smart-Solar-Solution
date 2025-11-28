# ☀️ Smart Solar Solution

**A comprehensive Android ecosystem digitizing the solar energy market by connecting customers, vendors, and technicians.**

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat&logo=android)
![Java](https://img.shields.io/badge/Language-Java-007396?style=flat&logo=java)
![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?style=flat&logo=firebase)
![Status](https://img.shields.io/badge/Status-Active_Development-brightgreen)

## 💡 Project Overview
Smart Solar Solution aims to streamline the fragmented solar industry. Instead of manual service booking and scattered pricing, this application provides a centralized platform for:
* **Dynamic Cost Estimation:** Calculating energy loads and recommending specific solar configurations.
* **Service Management:** End-to-end booking flow for installations and maintenance.
* **Vendor Operations:** Inventory and order management dashboard.

## 📱 Key Features

### 🔐 Secure Authentication & Role-Based Access
* Custom logic handling three distinct user personas: **Customer, Vendor, and Technician**.
* Admin-verification flow ensures only verified users access the platform.
* Integrated **JavaMail API** for automated transactional emails (Account Approvals).

### ⚡ Smart Load Calculator (Core Feature)
* Algorithms to calculate total wattage based on user appliance input (Fans, ACs, Lights).
* Automatically recommends Inverter size and Battery capacity based on calculated load.
* Provides real-time cost estimation.

### 🛠 Admin Dashboard
* **Real-time Data:** Fetches pending user requests from Cloud Firestore.
* **Actionable UI:** Custom adapters allow Admins to Approve/Reject users instantly.
* **Status Tracking:** Updates database triggers and notifies users via SMTP email background services.

## 🏗️ Technical Stack

| Category | Technology |
| :--- | :--- |
| **Native Development** | Java, Android SDK, XML |
| **Backend / Database** | Google Cloud Firestore (NoSQL) |
| **Authentication** | Custom Auth Logic + Firestore Integration |
| **Async Operations** | Executors & Handlers (Background Threading) |
| **Networking** | JavaMail API (SMTP) |
| **Version Control** | Git & GitHub |

## 📸 Screenshots
*(Add screenshots of your Login, Admin Panel, and Calculator screens here)*

<div style="display: flex; flex-direction: row;">
    <img src="placeholder_login.png" width="200" />
    <img src="placeholder_admin.png" width="200" />
    <img src="placeholder_home.png" width="200" />
</div>

## 🚀 Installation & Setup
1.  **Clone the repository**
    ```bash
    git clone [https://github.com/Talal-Rashid/Smart-Solar-Solution.git](https://github.com/Talal-Rashid/Smart-Solar-Solution.git)
    ```
2.  **Open in Android Studio**
    * File -> Open -> Select the cloned folder.
3.  **Firebase Configuration**
    * This project relies on `google-services.json`. Please request the file or connect your own Firebase project via the Firebase Console.
4.  **Build & Run**
    * Sync Gradle and run on an Emulator (API 24+) or physical device.

---
**Developed by Talal Rashid** *Software Engineering Student | Full Stack App & Web Developer*
# ☀️ Smart Solar Solution

**A sophisticated Engineering Decision Support System (EDSS) and multi-role marketplace designed to digitize the end-to-end solar installation lifecycle.**

## 🛠️ Tech Stack

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat&logo=android)
![Java](https://img.shields.io/badge/Language-Java-007396?style=flat&logo=java)
![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?style=flat&logo=firebase)
![Status](https://img.shields.io/badge/Status-Active_Development-brightgreen)

---

## 💡 Project Overview

The **Smart Solar Solution** is a full-stack Android ecosystem that bridges the gap between complex renewable energy engineering and the average consumer. It replaces fragmented, manual processes with a centralized, data-driven platform for system sizing, hardware procurement, and technical installation management.

## 📱 Key Modules & Role-Based Workflows

### ⚡ Engineering Decision Support (Core Module)

* **Solar Sizing Algorithm:** Automates system capacity requirements based on daily kWh consumption.
* **Geographic PSH Integration:** Utilizes regional **Peak Sun Hour (PSH)** constants (avg. 4.0 for Pakistan) to calculate precise solar panel count and inverter ratings.
* **Configuration Engine:** Automatically suggests battery AH capacity and inverter types (On-Grid/Off-Grid/Hybrid) based on user-defined energy topology.

### 🔐 Multi-Role Ecosystem

#### 👤 Customer Interface

* **Engineering Decision Support:** Direct access to the EDSS calculator and system sizing tools.
* **Unified Marketplace:** Browse solar hardware with dynamic category filtering and real-time stock status.
* **Order Tracking:** End-to-end visibility of hardware orders and service requests from payment to installation.

#### 🏪 Vendor Dashboard

* **Inventory Management:** Specialized tools for hardware suppliers to manage product listings, pricing, and stock levels.
* **Order Fulfillment:** Real-time monitoring of incoming hardware demands and logistics tracking.
* **Vendor Analytics:** Oversite of store performance within the Smart Solar marketplace.

#### 🛠️ Technician Terminal

* **Field Service Management:** Interface for assigned engineers to view installation schedules and customer site coordinates.
* **State Updates:** Direct capability to update terminal delivery status (Delivered/Installed) to trigger the final order lifecycle state.

####  Admin Dashboard (Central Governance)

* **Security Gatekeeping:** Manual verification and approval flow for new vendors and technicians to ensure platform integrity.
* **Order Lifecycle Control:** Centralized oversight of the **Order State Machine** (Pending → Warehouse → Assigned → Delivered).
* **Communication Management:** Oversight of background SMTP services via **JavaMail API** for transactional notifications.

### 🛠 Administrative Governance

* **Security Gatekeeping:** Manual verification flow for new vendors and technicians to ensure platform integrity.
* **Lifecycle Management:** Centralized oversight of the **Order State Machine** (Pending → Warehouse → Assigned → Delivered).
* **Automated Communications:** Background SMTP service via **JavaMail API** for transactional notifications and account approvals.

## 🏗️ System Architecture

* **Database Schema:** Denormalized **Firestore (NoSQL)** structure optimized for real-time synchronization and low-latency product filtering.
* **State Management:** Implementation of a robust lifecycle to maintain data consistency across three distinct user roles.
* **Asynchronous Networking:** Multi-threaded execution for networking tasks and database triggers to ensure a jank-free 60FPS UI experience.

## 🚀 Installation & Configuration

1. **Clone the Repository**
```bash
git clone https://github.com/Talal-Rashid/Smart-Solar-Solution.git

```


2. **Android Studio Setup**
* Import the project and ensure **Gradle 8.0+** is configured.


3. **Local Environment**
* Minimum SDK: API 24 (Nougat)
* Recommended: Android 12+ for optimal UI rendering.



---

**Developed by Talal Rashid** *Software Engineering Student | Full Stack App Developer*


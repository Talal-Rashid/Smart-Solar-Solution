# Smart Solar Solution

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Backend](https://img.shields.io/badge/Backend-Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![Database](https://img.shields.io/badge/Database-Cloud_Firestore-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![Status](https://img.shields.io/badge/Status-Completed-2EA44F?style=for-the-badge)

**An Engineering Decision Support System (EDSS) and multi-role marketplace for managing the solar installation lifecycle.**

Smart Solar Solution is an Android application designed to connect customers, solar equipment vendors, technicians, and administrators through a centralized platform. It combines automated solar system sizing, hardware procurement, order management, and installation coordination.

## Key Features

### 1. Engineering Decision Support System (EDSS)

The application's core engineering module helps customers estimate solar system requirements.

- **Energy Consumption Analysis:** Calculate system requirements using estimated daily energy consumption.
- **Peak Sun Hour (PSH) Calculations:** Use regional PSH values to estimate the required solar panel capacity.
- **Solar Panel Estimation:** Calculate the approximate number of panels required.
- **Battery Sizing:** Estimate battery capacity in ampere-hours (Ah).
- **Inverter Selection:** Support different system configurations, including on-grid, off-grid, and hybrid systems.

### 2. Multi-Role Marketplace

**Customer**
- Access solar system sizing tools.
- Browse solar equipment and product categories.
- View product availability.
- Place orders and track service requests.

**Vendor**
- Manage product listings, prices, and inventory.
- Monitor incoming orders.
- Manage order fulfillment.

**Technician**
- View assigned installation tasks.
- Access customer site information.
- Update delivery and installation statuses.

**Administrator**
- Review and approve vendor and technician registrations.
- Manage platform users and marketplace operations.
- Monitor order progression through its lifecycle.
- Oversee transactional email notifications.

### 3. Order Lifecycle Management

A centralized order workflow coordinates the different participants in the purchasing and installation process.

The intended lifecycle includes:

`Pending → Warehouse → Assigned → Delivered → Installed`

### 4. Notifications and Communication

- Email notifications through the JavaMail API.
- Transactional communication for relevant account and order events.

## Technology Stack

| Component | Technology |
|---|---|
| Platform | Android |
| Programming Language | Java |
| UI | XML |
| Backend | Firebase |
| Database | Cloud Firestore |
| Authentication | Firebase Authentication |
| Cloud Messaging | Firebase Cloud Messaging |
| Email | JavaMail API |
| Development Environment | Android Studio |

## Architecture and Implementation

- **Cloud Database:** Firebase Cloud Firestore for application data and synchronization.
- **Role-Based Access:** Separate application workflows for customers, vendors, technicians, and administrators.
- **Order Management:** Centralized order-state handling across different user roles.
- **Asynchronous Operations:** Background execution for network and database operations.

## Getting Started

### Prerequisites
- Android Studio
- Android SDK
- JDK compatible with the project's Gradle configuration
- Firebase project

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/Talal-Rashid/Smart-Solar-Solution.git
   ```

2. Open the project in Android Studio.

3. Configure Firebase:
   - Create or select a Firebase project.
   - Register the Android application using its package name.
   - Download the `google-services.json` configuration file.
   - Place it in the appropriate app module directory.

4. Ensure the project's Gradle dependencies and Android SDK configuration are available.

5. Sync the Gradle project and run the application on an emulator or compatible Android device.

## Project Status

Completed academic Final Year Project.

The repository contains the implementation of a multi-role solar marketplace and engineering decision support application.

# ☀️ Smart Solar Solution

> **Final Year Project (FYP)** > **Degree:** BS Software Engineering  
> **Supervisor:** Mr. Saeed Nasir

**Smart Solar Solution** is a unified mobile ecosystem designed to digitize the solar energy market. It connects customers, vendors, and technicians on a single platform to simplify the sale, purchase, customization, installation, and maintenance of solar power systems.

---

## 📖 Project Abstract
The objective of this project is to develop a mobile application that offers a complete **Solar System Installation Service**.

Traditionally, the solar market is fragmented—customers struggle to find reliable cost estimates, verified products, and trusted installers. This app bridges that gap by allowing users to:
1.  **Browse & Order** solar products (Panels, Inverters, Batteries).
2.  **Calculate** precise energy requirements via a smart Cost Estimator.
3.  **Book Services** for installation and maintenance.
4.  **Connect** with experts for consultation.

---

## 📱 Functional Modules

### 👤 Customer Module
* **Secure Authentication:** Sign-up with verification status (Pending/Approved).
* **Smart Cost Estimator:** A logic-based tool where users input their load (fans, lights, ACs) and get a recommended system size and cost estimate.
* **Product Marketplace:** A catalog of solar panels, inverters, and batteries with filtering (Price, Brand, Capacity).
* **Service Booking:** Schedule installations, cleaning, or repairs based on location.
* **Order Tracking:** Real-time status updates (Pending, Shipped, Installed).

### 🛡️ Admin / Vendor Module
* **User Management:** detailed dashboard to **Approve/Reject** new user registrations.
* **Automated Notifications:** Auto-sends emails via **JavaMail API** upon account approval.
* **Order Fulfillment:** Manage incoming product orders and service requests.
* **Inventory Management:** Add/Edit/Delete solar products in the catalog.

---

## 🏗️ Tech Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Java (Android SDK) |
| **Architecture** | MVC / MVVM Pattern |
| **Backend DB** | Google Cloud Firestore (NoSQL) |
| **Auth** | Custom Logic + Firestore (Role-Based Access) |
| **Notifications** | JavaMail API (SMTP) |
| **UI Design** | XML Layouts (Material Design) |

---

## 🔧 Current Implementation Status (Prototype)
- [x] **User Registration:** Complete with data capturing (Address, Pin, City).
- [x] **Admin Verification:** Admin panel lists pending users with "Approve" and "Reject" actions.
- [x] **Email System:** Integration of JavaMail to send welcome emails automatically.
- [x] **Login System:** Secure logic checking against Firestore "status" fields.
- [ ] **Solar Calculator:** (In Progress)
- [ ] **Product Catalog:** (In Progress)

---

## 👨‍🏫 Academic Details
* **Supervisor:** Saeed Nasir (`saeednasir@vu.edu.pk`)
* **Institution:** Virtual University of Pakistan
* **Context:** Developed as a capstone project demonstrating mobile development, database management, and system architecture skills.

---

### © 2025 Smart Solar Solution
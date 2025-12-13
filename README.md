## Digital Asset Management System – Overview

The **Digital Asset Management System (DAMS)** is a console-based application developed using **Java** and **MongoDB** that enables efficient storage, organization, and management of digital assets such as **images, videos, audio files, and documents**.

This project is designed to demonstrate the integration of Java application logic with a NoSQL database, providing complete **CRUD (Create, Read, Update, Delete)** functionality for managing digital resources.

---

### Project Objectives
- To store and manage different types of digital assets in a structured manner  
- To provide a simple, menu-driven console interface for users  
- To perform CRUD operations on asset metadata using MongoDB  
- To ensure centralized and scalable database connectivity  

---

### Technologies Used
- **Java (JDK 8+)** – Application logic  
- **MongoDB** – Asset metadata storage  
- **MongoDB GridFS** – Large file storage  
- **MongoDB Java Driver** – Database connectivity  

---

### Key Features
- Upload digital assets (images, videos, audio, documents)
- View assets categorized by type
- Search assets based on type
- Update asset metadata (tags)
- Delete assets securely
- Store files efficiently using MongoDB GridFS
- Simple and user-friendly console interface

---

### 🧩 Project Architecture
- **Model Layer**:  
  `Asset` – Represents digital asset details like name, type, tags, and upload date  

- **Data Access Layer**:  
  `AssetManager` – Handles all asset-related operations and database interactions  

- **Utility Layer**:  
  `MongoDBConnection` – Manages centralized MongoDB connection  

- **Main Layer**:  
  `Main` – Provides menu-driven user interaction  

---

### Application Workflow
1. User selects an option from the console menu  
2. The request is processed by the `AssetManager`  
3. MongoDB performs the required database operation  
4. Results or confirmation messages are displayed to the user  

---

### Future Enhancements
- Advanced search and filtering
- Asset categorization and versioning
- User authentication and roles
- Web-based UI
- Cloud storage integration

---

### Conclusion
The Digital Asset Management System offers a reliable and scalable solution for handling digital files efficiently. By combining Java and MongoDB, the project demonstrates practical implementation of database-driven applications and serves as a strong foundation for real-world asset management systems.

---
## Output Screenshots

Below are the screenshots showing the execution and output of the **Digital Asset Management System**.

<img width="1387" height="667" alt="Screenshot 2025-10-14 105925" src="https://github.com/user-attachments/assets/ddf7edc0-ebfa-4a4f-bfd7-16bf43b81dc8" />


<img width="1291" height="630" alt="Screenshot 2025-10-14 110041" src="https://github.com/user-attachments/assets/97162093-a530-4f9b-955f-4d8d54d6e189" />

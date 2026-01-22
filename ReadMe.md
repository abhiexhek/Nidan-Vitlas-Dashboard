# Nidan Vitals – Backend Service

## 📌 Project Overview
Nidan Vitals is a specialized backend service built to manage patient vital observations. Its primary function is to handle height and weight inputs to compute real-time Body Mass Index (BMI).

The service provides a suite of RESTful APIs designed to be frontend-agnostic, allowing seamless integration with any modern web or mobile application for searching, filtering, and health data tracking.

> **Developer Note:** This project focuses exclusively on backend engineering. The backend is fully production-ready and designed to be integrated with a UI of your choice. I don't have frontend technology knowledge so this project only have backend. The documentation is written using AI and due to time constraints and busy schedule I can't fully follow as instructed in the task. Sorry for that. Thank you!!!

## 🧩 Features
- RESTful API Architecture: Clean endpoints for managing vital observations  
- Automated BMI Logic: Real-time BMI calculation handled entirely on the server side  
- Data Integrity: Strict validation of all incoming health data  
- Advanced Querying: Native support for searching and filtering observations  
- Standardized Schema: Built using FHIR R4 data structures for healthcare interoperability  
- Flexible Persistence: Supports both H2 (in-memory) for testing and PostgreSQL for production  

## 🛠 Technical Stack

| Component          | Technology                    |
|-------------------|-------------------------------|
| Language           | Java 17+                      |
| Framework          | Spring Boot 3.x               |
| Healthcare Standard| HAPI FHIR (R4)                |
| Database           | H2 (Default) / PostgreSQL (Optional) |
| ORM                | Spring Data JPA               |
| Build Tool         | Maven                         |
| Utility            | Lombok                        |

## 🚀 Getting Started

### Prerequisites
- Java: JDK 17 or later  
- Maven: 3.8+  
- Git  

### 🔧 Installation & Setup

**Clone the Repository**
```bash
git clone https://github.com/abhiexhek/Nidan-Vitlas-Dashboard.git
cd TrigonalProject/vitals
```

**Build the Application**
```bash
mvn clean install
```

**Run the Service**
```bash
mvn spring-boot:run
```

The backend will be available at: http://localhost:8080

### 🗄 Database Configuration
```properties
# Default H2 In-Memory Database (development)
# To use PostgreSQL, update the following:

spring.datasource.url=jdbc:postgresql://localhost:5432/vitals
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

### 🔍 API Reference
```text
Action   Method   Endpoint                   Description
Create   POST     /api/observations          Submit height & weight
List     GET      /api/observations          Retrieve all records
Search   GET      /api/observations/search   Filter by patient or date

# Note: BMI is automatically calculated and stored whenever a new observation is posted.
```

### 📁 Project Structure
```text
vitals/
├── src/main/java/com/nidan/vitals
│   ├── controller/      # REST Endpoints
│   ├── model/           # FHIR Entities & DTOs
│   ├── service/         # BMI Logic & Business Rules
│   ├── config/          # Security & Bean Configs
│   └── NidanVitalsApplication.java
├── src/main/resources
│   └── application.properties
├── pom.xml
└── README.md
```

## 🤝 Integration & Scalability
- Frontend Agnostic: Can be consumed by React, Angular, Vue, or mobile apps (Flutter/Swift)  
- Clean Architecture: Separates business logic from API controllers for easy maintenance  
- FHIR Compliant: Ensures the data is ready for integration with larger Electronic Health Record (EHR) systems  

## 📌 Final Note
This project demonstrates backend proficiency in data validation, mathematical logic processing, and API design. While the frontend is not provided, the API is documented and structured to support a high-performance user interface.


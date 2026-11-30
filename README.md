
# OSA Home Telemonitoring System

**Home Telemonitoring System for Patients with Obstructive Sleep Apnea (OSA)**

Telemedicine Project  
Universidad CEU San Pablo — Biomedical Engineering — Academic Year 2026–2027

### Team — Group 6

- Sofía Locci
- Laura Marín
- Guillermo Lozano
- Manuela Torres

---

## 1. Project Overview

This project implements a home telemonitoring system for patients with Obstructive Sleep Apnea (OSA).

Patients can remotely report symptoms and acquire ECG and EMG signals using a BITalino device. The collected information is transmitted to a Hospital Server, where it is stored for subsequent review by authorized doctors.

Doctors can consult patient-reported symptoms, monitoring sessions and physiological recordings, add clinical notes and monitor physiological signals during active acquisitions.

The system has been developed as an educational prototype and is not intended for clinical diagnosis or treatment.

## 2. System Architecture

The system consists of three independent Java applications, each implemented as a separate Maven project.

| Application | Main Responsibilities |
|---|---|
| Patient | Registration, authentication, symptom reporting and physiological acquisition |
| Doctor | Patient history, physiological recordings, clinical notes and live monitoring |
| Server | Authentication, concurrent connections, persistent storage and administration |

All three applications provide graphical and console interfaces.

```mermaid
flowchart TD
    B[BITalino] --> P[Patient Application]
    P <-->|TCP - Port 8080| S[Hospital Server]
    D[Doctor Application] <-->|TCP - Port 8081| S
    A[Administrator] --> S
    S <--> DB[(SQLite Database)]
    S <--> F[Physiological Recording Files]
```

The communication ports are configurable. Patient and Doctor applications communicate with the Hospital Server through a custom text-based TCP protocol and do not access the database directly.

## 3. Repository Structure

```text
Telemedicine-Project-Final-/
├── Patient/
│   ├── src/
│   ├── docs/
│   ├── pom.xml
│   └── README.md
├── Doctor/
│   ├── src/
│   ├── docs/
│   ├── pom.xml
│   └── README.md
├── Server/
│   ├── src/
│   ├── docs/
│   ├── pom.xml
│   └── README.md
├── executables/
│   ├── telemedicine-patient.jar
│   ├── telemedicine-doctor.jar
│   └── telemedicine-server.jar
├── docs/
├── .gitignore
└── README.md
```

Each application contains its own source code, automated tests, Maven configuration and documentation.

## 4. System Requirements

### Software

- Java 21 for running the executable JARs.
- JDK 21 and Apache Maven for building and testing from source.
- IntelliJ IDEA or another Maven-compatible IDE (optional).
- Network connectivity between applications.
- Two available TCP communication ports on the server computer.

The executable JARs include all required runtime dependencies. Maven and IntelliJ IDEA are not required to run them.

### Hardware

Physical physiological acquisition requires a BITalino device, ECG and EMG sensors, electrodes and Bluetooth connectivity.

The Doctor and Server applications do not require physiological acquisition hardware.

## 5. Running the System

The precompiled applications are available in the [executables](executables/) directory.

Execute the following commands from the root directory of the repository.

### 5.1. Start the Hospital Server

Configure the administrator password using Windows PowerShell:

```powershell
$env:TELEMEDICINE_ADMIN_PASSWORD = "your_password"
```

Launch the server from the same terminal:

```powershell
java -jar executables/telemedicine-server.jar
```

Configure the communication ports and click **Start Server**.

Doctor accounts must be created by the administrator using the **Create Doctor** functionality.

### 5.2. Start the Patient and Doctor Applications

Launch each application in a separate terminal.

**Patient Application**

```powershell
java -jar executables/telemedicine-patient.jar
```

**Doctor Application**

```powershell
java -jar executables/telemedicine-doctor.jar
```

Use the following default connection parameters:

| Parameter | Patient | Doctor |
|---|---|---|
| Server IP | localhost | localhost |
| Server port | 8080 | 8081 |

When running the applications on different computers, replace `localhost` with the IP address of the computer running the Hospital Server.

Both communication ports are configurable.

### 5.3. Console Interfaces

The same JARs also provide console interfaces:

```powershell
java -cp executables/telemedicine-server.jar server.HospitalServer
java -cp executables/telemedicine-patient.jar patient.PatientApp
java -cp executables/telemedicine-doctor.jar doctor.DoctorApp
```

Run each command in a separate terminal. The Hospital Server must be started first, after configuring the administrator password.

## 6. Building and Testing

Each application can be compiled and tested independently.

### Build executable JARs

```powershell
mvn -f Patient/pom.xml clean package
mvn -f Doctor/pom.xml clean package
mvn -f Server/pom.xml clean package
```

### Update the executable distribution

```powershell
Copy-Item Patient/target/telemedicine-patient.jar executables/ -Force
Copy-Item Doctor/target/telemedicine-doctor.jar executables/ -Force
Copy-Item Server/target/telemedicine-server.jar executables/ -Force
```

### Run automated tests

```powershell
mvn -f Patient/pom.xml clean test
mvn -f Doctor/pom.xml clean test
mvn -f Server/pom.xml clean test
```

Each application can also be opened independently in IntelliJ IDEA using its corresponding `pom.xml`.

Further information about system validation is available in the [Test Evidence](docs/testing/test-evidence.md).

## 7. Data Persistence

The Hospital Server uses SQLite to store structured patient information, monitoring sessions, symptoms, acquisition metadata and clinical notes. Physiological samples are stored in individual TXT recording files.

The default storage structure within the repository is:

```text
Server/
└── data/
    ├── telemedicine.db
    └── acquisitions/
```

Storage directories and database tables are automatically created as needed.

Storage configuration is centralized in the `StorageConfig` class and can be customized without modifying the source code.

The default storage location is independent of the current working directory.

Patient and Doctor applications do not require a local database.

Runtime data is excluded from Git. Private patient information, credentials and physiological recordings must not be committed to the repository.

Further information is available in the [Server README](Server/README.md#4-data-persistence).

## 8. Project Documentation

### Application Documentation

| Application | Technical Overview | User Manual |
|---|---|---|
| Patient | [README](Patient/README.md) | [Patient User Manual](Patient/docs/patient-user-manual.md) |
| Doctor | [README](Doctor/README.md) | [Doctor User Manual](Doctor/docs/doctor-user-manual.md) |
| Server | [README](Server/README.md) | [Administrator User Manual](Server/docs/admin-user-manual.md) |

### General Documentation

| Document | Description |
|---|---|
| [Project Goals](docs/technical/project-goals.md) | Project objectives and condition justification |
| [Expected Functionality](docs/technical/expected-functionality.md) | Functional requirements and system capabilities |
| [Communication Protocol](docs/technical/protocol.md) | Communication messages and protocol specification |
| [Signal Justification](docs/technical/signal-justification.md) | Physiological signals and acquisition parameters |
| [Test Evidence](docs/testing/test-evidence.md) | Automated and acceptance test results |
| [System Diagrams](docs/diagrams/) | Architecture, UML and database diagrams |

Application-specific technical details and current limitations are described in the corresponding README files.


## 9. Development History

This project was developed collaboratively across several GitHub repositories and subsequently reorganized into three independent Maven projects to support independent compilation, testing and execution.

The following repositories document the different stages of development, including the original implementation, collaborative development and final submission.

| Repository | Description |
|---|---|
| [Telemedicine-Project](https://github.com/Guilemm/Telemedicine-Project) | Initial project development |
| [Telemedicine-Project-OOP](https://github.com/Sofialoccig/Telemedicine-Project-OOP) | Collaborative development and object-oriented implementation |
| [Telemedicine-Project-Final](https://github.com/Guilemm/Telemedicine-Project-Final-) | Final submission with three independent Maven applications |

The original repositories preserve the development history and individual contributions made throughout the project.

Access to private repositories requires GitHub authentication and the corresponding repository permissions.

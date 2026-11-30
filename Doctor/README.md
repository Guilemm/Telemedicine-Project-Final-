
# Doctor Application

**Home Telemonitoring System for Patients with Obstructive Sleep Apnea (OSA)**

Telemedicine Project  
Universidad CEU San Pablo — Biomedical Engineering — Academic Year 2026–2027

### Team — Group 6

- Sofía Locci
- Laura Marín
- Guillermo Lozano
- Manuela Torres

---

## 1. Overview

The Doctor Application allows authorized doctors to remotely access patient information, reported symptoms, physiological recordings and clinical notes through the Hospital Server.

The application also supports live visualization of ECG and EMG signals during active patient acquisitions.

It is one of the three independent applications of the system:

- Patient Application.
- Doctor Application.
- Hospital Server.

Both graphical and console interfaces are available.

This project is an educational prototype and is not intended for clinical diagnosis or treatment.

## 2. Main Functionalities

- Doctor authentication.
- Retrieval and selection of registered patients.
- Consultation of patient-reported symptoms.
- Consultation of monitoring sessions and physiological acquisitions.
- Retrieval of stored ECG and EMG recordings.
- Consultation of existing clinical notes.
- Creation of new clinical notes.
- Live physiological signal monitoring (GUI only).
- Communication error handling.
- Manual disconnection and reconnection.

Doctor accounts must be created by an authorized administrator through the Hospital Server.

Doctors cannot register independently through the Doctor Application.

## 3. Communication with the Server

The Doctor Application communicates with the Hospital Server through TCP connections.

The default connection parameters are:

| Parameter | Default value |
|---|---|
| Server IP address | localhost |
| Doctor communication port | 8081 |

Both parameters are configurable.

Communication is based on the custom text-based protocol of the project:

- UTF-8 encoding.
- Newline-delimited messages.
- Pipe-separated fields.
- Request-response communication.

The Doctor Application sends requests to authenticate doctors, retrieve patient information, access physiological recordings and manage clinical notes.

The complete specification is available in the [Communication Protocol](../docs/technical/protocol.md).

The Doctor Application does not connect directly to SQLite or access physiological recording files through the local filesystem.

All information is retrieved from the Hospital Server through the communication protocol.

For further information, see [Server Data Persistence](../Server/README.md#4-data-persistence).

## 4. Patient Information and Physiological Monitoring

### 4.1. Patient Information

After authentication, doctors can select a registered patient and access the available clinical information.

The application provides access to:

- Patient-reported symptoms and submission timestamps.
- Monitoring sessions.
- Physiological acquisition identifiers.
- Acquisition start and end times.
- Acquisition statuses.
- Stored physiological recordings.
- Clinical notes.

Doctors can review the original information without modifying patient-reported symptoms or physiological recordings.

### 4.2. Clinical Notes

Doctors can add clinical observations associated with a selected patient.

Clinical notes are stored by the Hospital Server and include the corresponding patient, doctor and timestamp.

Previously stored notes can be retrieved during subsequent consultations.

### 4.3. Physiological Monitoring

The graphical interface supports remote visualization of ECG and EMG during active patient acquisitions.

| Parameter | Configuration |
|---|---|
| Physiological signals | ECG and EMG |
| Patient sampling frequency | 100 Hz |
| Patient transmission block | 500 samples per signal |
| Approximate block duration | 5 seconds |
| Signal representation | Raw ADC counts |

The Doctor Application periodically requests physiological samples from the Hospital Server.

Since the Patient Application transmits samples in blocks, live monitoring is subject to acquisition, transmission and polling delays.

Stopping live monitoring does not interrupt the physiological acquisition being performed by the patient.

For further information, see the [Signal Justification](../docs/technical/signal-justification.md).

## 5. Requirements

### Software

- Java 21 for execution.
- JDK 21 for development and compilation.
- Apache Maven 3.9.x recommended for building and testing.
- IntelliJ IDEA or another Maven-compatible IDE (optional).
- A running Hospital Server reachable from the doctor's computer.
- A valid doctor account created by the administrator.

### Maven Dependencies

| Dependency | Version | Purpose |
|---|---|---|
| JUnit Jupiter | 5.11.0 | Automated testing |

All dependencies are defined in `pom.xml` and downloaded automatically by Maven.

The precompiled executable JAR includes all required runtime components.

### Hardware

No additional physiological acquisition hardware is required.

The Doctor Application does not require:

- A BITalino device.
- ECG or EMG sensors.
- Bluetooth connectivity to BITalino.
- A local SQLite database.

All clinical information and physiological data are retrieved through the Hospital Server.

## 6. How to Run

The Hospital Server must be running before connecting the Doctor Application.

A doctor account must have been previously created by the administrator.

See the [Administrator User Manual](../Server/docs/admin-user-manual.md).

All commands below must be executed from the root directory of the repository.

### 6.1. Running the Executable JAR

**Graphical interface (recommended)**

```powershell
java -jar executables/telemedicine-doctor.jar
```

**Console interface**

```powershell
java -cp executables/telemedicine-doctor.jar doctor.DoctorApp
```

Both interfaces are included in the same executable JAR.

Maven and IntelliJ IDEA are not required to run the precompiled application.

### 6.2. Building from Source

To compile the application, execute its automated tests and generate the executable JAR:

```powershell
mvn -f Doctor/pom.xml clean package
```

The executable JAR is generated at:

`Doctor/target/telemedicine-doctor.jar`

To update the executable distribution using Windows PowerShell:

```powershell
Copy-Item Doctor/target/telemedicine-doctor.jar executables/ -Force
```

### 6.3. Running from IntelliJ IDEA

Open `Doctor/pom.xml` as an independent Maven project and run the corresponding main class.

| Interface | Main class |
|---|---|
| Doctor GUI | `doctor.DoctorGUI` |
| Doctor Console | `doctor.DoctorApp` |

### 6.4. Using the Application

1. Launch the Doctor Application.
2. Enter the Hospital Server IP address and doctor communication port.
3. Authenticate using existing doctor credentials.
4. Select a registered patient.
5. Review the available symptoms and physiological acquisition history.
6. Retrieve stored physiological recordings if required.
7. Review or add clinical notes.
8. Start live physiological monitoring if required.
9. Stop live monitoring when finished.
10. Disconnect from the Hospital Server.

Use `localhost` when the Doctor Application and Hospital Server are running on the same computer.

For remote connections, use the IP address and communication port provided by the administrator.

Full instructions and troubleshooting are available in the [Doctor User Manual](docs/doctor-user-manual.md).

## 7. Module Structure

The Doctor Application is an independent Maven project containing its own source code, dependencies, automated tests and documentation.

```text
Doctor/
├── pom.xml
├── README.md
├── docs/
│   ├── doctor-user-manual.md
│   └── images/
└── src/
    ├── main/
    │   └── java/
    │       └── doctor/
    └── test/
        └── java/
            └── doctor/
```

The main software components are:

| Component | Responsibility |
|---|---|
| `DoctorGUI` | Graphical user interface |
| `DoctorApp` | Console user interface |
| `DoctorClient` | TCP communication with the Hospital Server |
| Doctor data models | Representation of doctor and patient-related information |

The application can be compiled independently of the Patient and Server source code.

## 8. Testing

The Doctor Application includes automated JUnit 5 tests covering doctor-side functionality and communication with the Hospital Server.

Tests can be executed independently using:

```powershell
mvn -f Doctor/pom.xml clean test
```

Alternatively, automated tests can be executed directly from IntelliJ IDEA.

Further information is available in the [Test Evidence](../docs/testing/test-evidence.md).

Complete communication with the Hospital Server and the retrieval and visualization of physiological data must also be validated through integration and acceptance tests.

## 9. Current Limitations

- The application is an educational prototype.
- TCP communication is not encrypted using TLS.
- Physiological signals are represented as raw ADC counts.
- Live physiological monitoring is subject to acquisition, transmission and polling delays.
- Live monitoring depends on an active patient acquisition.
- The system does not automatically diagnose OSA.
- The console interface does not provide graphical live signal visualization.
- Communication failures may require manual reconnection.

## 10. Data Protection

The Doctor Application requires authentication before providing access to patient information.

Clinical information and physiological recordings are retrieved through the Hospital Server.

Doctors should keep authentication credentials private and avoid distributing patient information outside the system.

Personal information, credentials and private physiological recordings must not be committed to the GitHub repository.

Only synthetic or appropriately anonymized data should be used for testing and demonstrations.

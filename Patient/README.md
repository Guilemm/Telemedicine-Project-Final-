# Patient Application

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

The Patient Application is the client used by patients with Obstructive Sleep Apnea (OSA). It allows patients to report OSA-related symptoms and acquire ECG and EMG signals using BITalino.

The information is transmitted to the Hospital Server, where it is validated, processed and stored for subsequent review by authorized doctors.

It is one of the three independent applications of the system:

- Patient Application.
- Doctor Application.
- Hospital Server.

Both graphical and console interfaces are available.

This project is an educational prototype and is not intended for clinical diagnosis or treatment.

## 2. Main Functionalities

- Dynamic patient registration and authentication.
- Automatic monitoring session creation after login.
- Reporting of OSA-related symptoms:
  - Daytime sleepiness.
  - Morning headache.
  - Nighttime awakenings.
  - Non-restorative sleep.
- ECG and EMG acquisition using BITalino.
- Physiological signal transmission to the Hospital Server.
- Graphical visualization of acquired signals (GUI only).
- Acquisition start and stop management.
- Communication error detection and manual reconnection.

Symptom reporting does not require a BITalino device.

## 3. Communication with the Server

The Patient Application communicates with the Hospital Server through TCP connections.

The default connection parameters are:

| Parameter | Default value |
|---|---|
| Server IP address | localhost |
| Patient communication port | 8080 |

Both parameters are configurable.

The applications use a custom text-based communication protocol:

- UTF-8 encoding.
- Newline-delimited messages.
- Pipe-separated fields.
- Socket read timeout of 10 seconds.

The main commands used by the Patient Application are:

| Command | Purpose |
|---|---|
| REGISTER | Register a new patient account. |
| LOGIN | Authenticate an existing patient. |
| SYMPTOMS | Submit patient-reported symptoms. |
| SIGNAL_START | Initialize a physiological acquisition. |
| SIGNAL_DATA | Transmit physiological samples. |
| SIGNAL_END | Notify normal acquisition termination. |
| SIGNAL_END_ERROR | Notify acquisition termination due to an error. |
| DISCONNECT | Close the patient connection. |

Patient credentials cannot be empty or contain the `|` character or control characters.

The complete specification is available in the [Communication Protocol](../docs/technical/protocol.md).

The Patient Application does not connect directly to SQLite or access physiological recording files. All persistent data is managed by the Hospital Server.

For further information, see [Server Data Persistence](../Server/README.md#4-data-persistence).

## 4. Physiological Signal Acquisition

The Patient Application acquires ECG and EMG signals using BITalino.

| Parameter | Configuration |
|---|---|
| ECG channel | A2 |
| EMG channel | A1 |
| Sampling frequency | 100 Hz |
| Block size | 500 samples per signal |
| Block duration | Approximately 5 seconds |
| Signal representation | Raw ADC counts |
| Device communication | Bluetooth |

The `BitalinoManager` class is responsible for:

- BITalino device discovery.
- Device connection and disconnection.
- Physiological acquisition.
- ECG and EMG channel extraction.
- Acquisition error management.

The BITalino communication port can be configured through the Patient Application.

ECG and EMG samples are transmitted to the Hospital Server in separate `SIGNAL_DATA` messages.

The physiological samples are stored on the server and can subsequently be retrieved by authorized doctors.

For further information, see the [Signal Justification](../docs/technical/signal-justification.md).

## 5. Requirements

### Software

- Java 21 for execution.
- JDK 21 for development and compilation.
- Apache Maven 3.9.x recommended for building and testing.
- IntelliJ IDEA or another Maven-compatible IDE (optional).
- A running Hospital Server reachable from the patient's computer.

### Maven Dependencies

| Dependency | Version | Purpose |
|---|---|---|
| JUnit Jupiter | 5.11.0 | Automated testing |
| jSerialComm | 2.11.2 | BITalino serial communication |

All dependencies are defined in `pom.xml` and downloaded automatically by Maven.

The precompiled executable JAR includes all required runtime dependencies.

### Hardware

The following hardware is required only for physical physiological acquisition:

- BITalino device with sufficient battery charge.
- ECG sensor connected to A2.
- EMG sensor connected to A1.
- Appropriate electrodes.
- Bluetooth connectivity.
- An available communication port associated with BITalino.

On Windows, communication ports may be identified using names such as `COM3`, `COM4` or `COM5`.

## 6. How to Run

The Hospital Server must be running before connecting the Patient Application.

See the [Administrator User Manual](../Server/docs/admin-user-manual.md).

All commands below must be executed from the root directory of the repository.

### 6.1. Running the Executable JAR

**Graphical interface (recommended)**

```powershell
java -jar executables/telemedicine-patient.jar
```

**Console interface**

```powershell
java -cp executables/telemedicine-patient.jar patient.PatientApp
```

Both interfaces are included in the same executable JAR.

Maven and IntelliJ IDEA are not required to run the precompiled application.

### 6.2. Building from Source

To compile the application, execute its automated tests and generate the executable JAR:

```powershell
mvn -f Patient/pom.xml clean package
```

The executable JAR is generated at:

`Patient/target/telemedicine-patient.jar`

To update the executable distribution using Windows PowerShell:

```powershell
Copy-Item Patient/target/telemedicine-patient.jar executables/ -Force
```

### 6.3. Running from IntelliJ IDEA

Open `Patient/pom.xml` as an independent Maven project and run the corresponding main class.

| Interface | Main class |
|---|---|
| Patient GUI | `patient.PatientGUI` |
| Patient Console | `patient.PatientApp` |

### 6.4. Using the Application

1. Launch the Patient Application.
2. Enter the Hospital Server IP address and patient communication port.
3. Register a new account or authenticate using existing credentials.
4. Report the corresponding OSA-related symptoms.
5. Configure the BITalino device if physiological acquisition is required.
6. Start the physiological acquisition.
7. Verify that physiological samples are being received.
8. Stop the acquisition when finished.
9. Disconnect from the Hospital Server.

Use `localhost` when the Patient Application and Hospital Server are running on the same computer.

For remote connections, use the IP address and communication port provided by the administrator.

Full instructions and troubleshooting are available in the [Patient User Manual](docs/patient-user-manual.md).

## 7. Module Structure

The Patient Application is an independent Maven project containing its own source code, dependencies, automated tests and documentation.

```text
Patient/
├── pom.xml
├── README.md
├── docs/
│   ├── patient-user-manual.md
│   └── images/
└── src/
    ├── main/
    │   └── java/
    │       ├── ceu/
    │       │   └── biolab/
    │       └── patient/
    └── test/
        └── java/
            └── patient/
```

The main software components are:

| Component | Responsibility |
|---|---|
| `PatientGUI` | Graphical user interface |
| `PatientApp` | Console user interface |
| `PatientClient` | TCP communication with the Hospital Server |
| `BitalinoManager` | BITalino connection and physiological acquisition |
| `Patient` | Patient data model |
| `Symptoms` | Patient-reported symptom information |
| `ceu.biolab` | BITalino API classes |

The application can be compiled independently of the Doctor and Server source code.

## 8. Testing

The Patient Application includes automated JUnit 5 tests covering:

- Patient data model.
- Credential validation.
- Symptom management.
- Patient communication protocol.
- Patient application behavior.
- BITalino-related functionality.

Tests can be executed independently using:

```powershell
mvn -f Patient/pom.xml clean test
```

Alternatively, automated tests can be executed directly from IntelliJ IDEA.

Further information is available in the [Test Evidence](../docs/testing/test-evidence.md).

Physical BITalino acquisition and complete system communication must also be validated through integration and acceptance tests.

## 9. Current Limitations

- The application is an educational prototype.
- TCP communication is not encrypted using TLS.
- Physiological signals are represented as raw ADC counts.
- Physiological samples are transmitted in blocks rather than individually.
- The system does not automatically diagnose OSA.
- Bluetooth or network communication failures may interrupt acquisitions.
- Reconnection must be performed manually.
- Interrupted physiological acquisitions are not automatically resumed.
- The console interface does not provide graphical signal visualization.

## 10. Data Protection

Patient credentials, symptoms and physiological samples are transmitted to the Hospital Server.

Persistent information is managed exclusively by the Hospital Server.

Personal information, credentials and private physiological recordings must not be committed to the GitHub repository.

Only synthetic or appropriately anonymized data should be used for testing and demonstrations.

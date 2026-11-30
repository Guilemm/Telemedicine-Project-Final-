
# Expected Functionality and Implementation Status

## 1. Purpose

This document describes the implementation of the OSA Telemedicine System according to the mandatory project requirements (R1–R11) and the optional extensions.

The system consists of three independent Java applications: Patient Application, Doctor Application and Hospital Server. Each application is implemented as a separate Maven project and provides graphical and console interfaces.

## 2. Mandatory Requirements

### R1 – Select and Justify a Chronic Condition

The selected condition is Obstructive Sleep Apnea (OSA).

The system combines patient-reported symptoms with ECG and EMG measurements acquired using BITalino.

**Evidence:** [Project Goals](project-goals.md) and [Signal Justification](signal-justification.md).

**Status:** Documented. Final confirmation of the physical acquisition configuration is pending.

### R2 – Patient-Reported Symptoms

Authenticated patients can report four symptoms:

- Daytime sleepiness.
- Morning headache.
- Nighttime awakenings.
- Non-restorative sleep.

The server validates the submitted information and stores it in SQLite with the corresponding patient identifier, session ID and timestamp.

**Main classes:** `Symptoms`, `PatientApp`, `PatientGUI`, `PatientClient`, `PatientHandler`, `DatabaseManager`.

**Status:** Implemented and tested.

### R3 – BITalino Acquisition

The Patient Application acquires ECG and EMG using BITalino.

| Parameter | Configuration |
|---|---|
| ECG channel | A2, index 1 |
| EMG channel | A1, index 0 |
| Sampling frequency | 100 Hz |
| Block size | 500 samples per signal |
| Block duration | Approximately 5 seconds |
| Units | Raw ADC counts |
| Device communication | Bluetooth |

The samples are transmitted separately to the Hospital Server and stored in individual TXT files.

By default, physiological recording files are stored in `Server/data/acquisitions/`.

The BITalino communication port can be configured through the Patient Application without modifying the source code.

**Main classes:** `BitalinoManager`, `PatientApp`, `PatientGUI`, `PatientClient`, `PatientHandler`, `PhysiologicalFileManager`.

**Evidence:** [Signal Justification](signal-justification.md).

**Status:** Implemented and software-tested. Successful physical acquisition requires confirmed acceptance evidence.

### R4 – Monitoring Sessions

A monitoring session is automatically created after successful patient authentication.

Each session has a unique identifier, patient identifier, start timestamp and end timestamp.

A session may contain multiple symptom submissions and physiological acquisitions.

Each physiological acquisition has its own identifier, timestamps and status:

- `ACTIVE`
- `COMPLETED`
- `INTERRUPTED`

Patients can manually start and stop physiological acquisitions.

Monitoring sessions and acquisition metadata are stored in SQLite, while physiological samples are stored in individual TXT files.

**Main classes:** `PatientHandler`, `DatabaseManager`, `PhysiologicalFileManager`.

**Status:** Implemented. Session creation and acquisition timestamps verified. Normal session termination requires final acceptance verification.

### R5 – Network Communication

The system uses three independent Java applications communicating through TCP/IP sockets.

The default server communication ports are:

| Connection | Default port |
|---|---|
| Patient connections | 8080 |
| Doctor connections | 8081 |

Both communication ports can be configured before starting the Hospital Server.

The Patient and Doctor applications allow users to configure the server IP address and corresponding communication port without modifying the source code.

The applications can operate on the same computer or on different computers connected through a network.

Communication uses a documented text-based application protocol.

**Main classes:** `PatientClient`, `PatientHandler`, `HospitalServer`, `DoctorClient`, `DoctorHandler`.

**Evidence:** [Communication Protocol](protocol.md).

**Status:** Implemented. Local TCP communication verified. Communication between separate computers requires confirmed acceptance evidence.

### R6 – Patient-Specific Storage

The system uses a hybrid persistence model:

- SQLite stores structured patient information, sessions, symptoms, acquisition metadata, doctor accounts and clinical annotations.
- TXT files store physiological samples and recording information.

Patient usernames, session identifiers and acquisition identifiers associate information with the corresponding patient and monitoring session.

The default storage structure within the repository is:

```text
Server/
└── data/
    ├── telemedicine.db
    └── acquisitions/
```

Storage configuration is centralized in the `StorageConfig` class.

The default storage location is resolved from the application location rather than the current working directory.

The database and physiological recording directories can be customized using Java system properties without modifying the source code.

New acquisition file paths are stored as absolute paths in SQLite.

The Patient and Doctor applications do not directly access the database or physiological recording files. All persistent data is managed exclusively by the Hospital Server.

**Main classes:** `DatabaseManager`, `PhysiologicalFileManager`, `StorageConfig`.

**Evidence:** [Server README](../../Server/README.md#4-data-persistence).

**Status:** Implemented. Symptom storage and interrupted acquisition persistence verified. Multiple-patient data separation and persistence after application restart require final acceptance verification.

### R7 – Concurrent Server

The Hospital Server supports multiple simultaneous patient and doctor connections.

Each client connection is managed independently through a separate handler thread.

Automated tests verify:

- 10 concurrent patient connections.
- 5 gradual patient connections.

Individual client disconnections do not require the Hospital Server to terminate.

**Main classes:** `HospitalServer`, `PatientHandler`, `DoctorHandler`, `MultiplePatientsTest`.

**Status:** Implemented and automated tests passed. Complete simultaneous monitoring and data exchange between independent patient clients require final acceptance evidence.

### R8 – Controlled Administrator Shutdown

The administrator can request a controlled server shutdown through either the graphical or console interface.

Authentication uses the `TELEMEDICINE_ADMIN_PASSWORD` environment variable.

The administrator password is not hardcoded in the Java source code.

Before shutdown, the server checks the number of active clients and requests confirmation when clients are connected.

The administrator can confirm or cancel the operation.

An incorrect administrator password prevents the shutdown operation.

**Main classes:** `HospitalServer`, `ServerGUI`.

**Evidence:** [Administrator User Manual](../../Server/docs/admin-user-manual.md).

**Status:** Implemented. Manual shutdown confirmation and cancellation tests passed.

### R9 – Basic Robustness

The system handles invalid inputs and communication failures, including:

- Requests without authentication.
- Malformed protocol messages.
- Invalid symptom values.
- Invalid physiological samples.
- Server unavailability.
- Unexpected patient disconnection.
- BITalino communication errors.

An interrupted physiological acquisition can be finalized with the `INTERRUPTED` status.

The Patient Application informs the user when a communication failure occurs and allows manual reconnection.

Interrupted physiological acquisitions are not automatically resumed. A new acquisition must be initiated when necessary.

**Main classes:** `PatientApp`, `PatientGUI`, `PatientClient`, `PatientHandler`, `BitalinoManager`, `PhysiologicalFileManager`.

**Status:** Implemented and automated tests passed. Physical BITalino disconnection during active streaming requires final acceptance verification.

### R10 – Message Formats and Behavior

The application uses a custom text-based communication protocol over TCP.

The protocol uses:

- UTF-8 encoding.
- Newline-delimited messages.
- Pipe-separated fields.

The patient protocol supports:

- `REGISTER`
- `LOGIN`
- `SYMPTOMS`
- `SIGNAL_START`
- `SIGNAL_DATA`
- `SIGNAL_END`
- `SIGNAL_END_ERROR`
- `DISCONNECT`

The doctor protocol supports authentication, patient selection, clinical information retrieval, physiological recording retrieval, clinical note management and live physiological monitoring.

Message formats, responses, identification rules and error handling are described in the communication protocol documentation.

**Main classes:** `PatientClient`, `PatientHandler`, `DoctorClient`, `DoctorHandler`.

**Evidence:** [Communication Protocol](protocol.md).

**Status:** Implemented. Final consistency review between documentation and source code is pending.

### R11 – Reproducible Submission

The project is organized into three independent Maven applications:

- `Patient/`
- `Doctor/`
- `Server/`

Each application contains its own Java source code, Maven configuration, automated tests, README and user manual.

The final submission includes:

- Complete Java source code.
- Independent Maven build configurations and dependencies.
- Three executable JAR distributions.
- Application compilation and execution instructions.
- Patient and Doctor user manuals.
- Administrator manual.
- Technical documentation and relevant diagrams.
- Acceptance test evidence.

The executable applications are available in the `executables/` directory:

| Application | Executable |
|---|---|
| Patient | `telemedicine-patient.jar` |
| Doctor | `telemedicine-doctor.jar` |
| Server | `telemedicine-server.jar` |

Each executable JAR provides both graphical and console interfaces.

Java 21 is required to run the applications. Maven and IntelliJ IDEA are not required when using the precompiled JARs.

Server addresses, communication ports, BITalino communication ports and storage locations can be configured without modifying the Java source code.

**Evidence:**

- [General README](../../README.md)
- [Patient README](../../Patient/README.md)
- [Doctor README](../../Doctor/README.md)
- [Server README](../../Server/README.md)
- [Test Evidence](../testing/test-evidence.md)

**Status:** Independent Maven builds and executable JARs generated and launched successfully. Final documentation and acceptance evidence review in progress.

## 3. Optional Functionalities

| Functionality | Implementation status |
|---|---|
| Graphical user interfaces | Patient, Doctor and Server graphical interfaces implemented. |
| Doctor Application | Patient selection, historical data review, physiological recording retrieval and clinical annotations implemented. |
| Database persistence | SQLite implemented for structured data storage and retrieval. |
| User authentication and dynamic registration | Implemented. Secure password storage remains incomplete. |
| Real-time physician monitoring | Implemented and operational through the graphical Doctor Application. |
| Secure network communication (TLS) | Not implemented. |
| Additional web, mobile or messaging interface | Not implemented. |

### 3.1. Doctor Application

The Doctor Application operates independently and communicates with the Hospital Server over the network.

Authorized doctors can:

- Select registered patients.
- Review patient-reported symptoms.
- Consult monitoring sessions and physiological acquisitions.
- Retrieve stored physiological recordings.
- Review and add clinical notes.
- Monitor ECG and EMG signals during active patient acquisitions.

Clinical annotations are stored separately from the original patient measurements.

Doctors cannot modify the original patient-reported symptoms or physiological recordings through the application.

Further information is available in the [Doctor README](../../Doctor/README.md) and [Doctor User Manual](../../Doctor/docs/doctor-user-manual.md).

### 3.2. Real-Time Physician Monitoring

The graphical Doctor Application supports live visualization of ECG and EMG signals during active patient acquisitions.

The Doctor Application periodically requests physiological samples from the Hospital Server.

The monitoring mechanism does not require direct communication between the Patient and Doctor applications.

Since physiological samples are transmitted in blocks, live visualization is subject to acquisition, transmission and polling delays.

Stopping live monitoring does not interrupt the physiological acquisition being performed by the patient.

### 3.3. Authentication and Security Limitations

Patient registration and authentication, doctor authentication and administrator authentication are implemented.

Doctor accounts are created by an authorized administrator.

The administrator password is configured through an environment variable rather than being hardcoded in the source code.

However, the current implementation has the following security limitations:

- Patient passwords are stored in plaintext.
- Doctor passwords are stored using unsalted SHA-256.
- TCP communication is not encrypted using TLS.

Therefore, the secure password storage and secure network communication requirements are not fully satisfied.

The system is an educational prototype and must not be used for real clinical patient management.

## 4. Automated Testing

The three independent Maven projects include automated JUnit 5 test suites.

The recorded Maven Surefire test results are:

| Application | Tests | Passed | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|---:|
| Patient | 46 | 46 | 0 | 0 | 0 |
| Doctor | 40 | 40 | 0 | 0 | 0 |
| Server | 10 | 10 | 0 | 0 | 0 |
| **Total** | **96** | **96** | **0** | **0** | **0** |

### 4.1. Patient Application Tests

| Test class | Tests passed |
|---|---:|
| `BitalinoManagerTest` | 1 |
| `PatientTest` | 10 |
| `PatientClientProtocolTest` | 10 |
| `PatientAppTest` | 16 |
| `SymptomsTest` | 9 |
| **Total** | **46** |

### 4.2. Doctor Application Tests

| Test class | Tests passed |
|---|---:|
| `DoctorTest` | 9 |
| `DoctorClientTest` | 31 |
| **Total** | **40** |

### 4.3. Hospital Server Tests

| Test class | Tests passed |
|---|---:|
| `MultiplePatientsTest` | 2 |
| `PatientHandlerTest` | 8 |
| **Total** | **10** |

### 4.4. Running Automated Tests

The automated test suites can be executed independently using the following commands from the root directory of the repository:

```powershell
mvn -f Patient/pom.xml clean test
mvn -f Doctor/pom.xml clean test
mvn -f Server/pom.xml clean test
```

Maven Surefire generates individual test reports in the corresponding `target/surefire-reports/` directories.

Detailed acceptance scenarios, expected results, observed results and limitations are documented in the [Test Evidence](../testing/test-evidence.md).

Passing the automated test suites does not replace physical BITalino validation or the required manual acceptance tests.


## 5. Implementation Summary

All mandatory system functionalities have been implemented and are operational.

The system supports:

- Physical ECG and EMG acquisition using BITalino.
- Controlled handling of acquisition interruptions.
- Monitoring session initialization and termination.
- Concurrent patient connections.
- Patient-specific data storage and separation.
- Persistent data retrieval after server restart.
- Network communication between independent applications.
- Doctor access to historical patient information.
- Real-time physiological signal monitoring.
- Controlled administrator shutdown.

The three independent Maven applications have been successfully built, and their executable JARs are available in the `executables/` directory.

The recorded automated test results show 96 successful tests, with no failures, errors or skipped tests.

The known security limitations are described in Section 3.3.

Further testing evidence is available in the [Test Evidence](../testing/test-evidence.md).

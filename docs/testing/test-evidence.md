
# Test Evidence - OSA Telemedicine System

## 1. Purpose

This document summarizes the verification and acceptance testing performed for the OSA Telemedicine System.

The testing process covers:

- Patient Application functionality.
- Doctor Application functionality.
- Communication protocol.
- Server-side validation.
- Concurrent client connections.
- Physiological signal acquisition.
- Monitoring session management.
- Persistent storage.
- Administrator operations.
- Error handling and recovery.
- Independent application compilation and execution.

Testing includes automated JUnit tests, manual functional tests and physical BITalino testing performed by the project team.

## 2. Test Environment

The system was tested using:

- Windows operating system.
- Java 21.
- Apache Maven.
- IntelliJ IDEA.
- JUnit 5.11.0.
- TCP/IP sockets.
- SQLite.
- SQLite JDBC 3.50.3.0.
- jSerialComm 2.11.2.
- BITalino hardware.

The tested applications include:

- PatientApp and PatientGUI.
- DoctorApp and DoctorGUI.
- HospitalServer and ServerGUI.

Each application is organized as an independent Maven project with its own source code, dependencies and automated test suite.

Default communication ports:

| Connection | Default port |
|---|---:|
| Patient connections | 8080 |
| Doctor connections | 8081 |

Both ports are configurable.

Automated network tests use local test servers and available local ports where appropriate.

Synthetic patient accounts and test information are used during software validation.

## 3. Automated Test Summary

The final repository contains three independent automated test suites.

The recorded Maven Surefire results confirm:

**96/96 automated tests passed.**

| Application | Tests | Passed | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|---:|
| Patient | 46 | 46 | 0 | 0 | 0 |
| Doctor | 40 | 40 | 0 | 0 | 0 |
| Server | 10 | 10 | 0 | 0 | 0 |
| **Total** | **96** | **96** | **0** | **0** | **0** |

### 3.1. Patient Application Tests

| Test class | Tests passed |
|---|---:|
| BitalinoManagerTest | 1 |
| PatientTest | 10 |
| PatientClientProtocolTest | 10 |
| PatientAppTest | 16 |
| SymptomsTest | 9 |
| **Total** | **46** |

### 3.2. Doctor Application Tests

| Test class | Tests passed |
|---|---:|
| DoctorTest | 9 |
| DoctorClientTest | 31 |
| **Total** | **40** |

### 3.3. Hospital Server Tests

| Test class | Tests passed |
|---|---:|
| MultiplePatientsTest | 2 |
| PatientHandlerTest | 8 |
| **Total** | **10** |

### 3.4. Automated Test Coverage

The automated tests cover the following areas:

| Test area | Verification |
|---|---|
| Patient credentials | Input validation |
| Doctor credentials | Input validation |
| Symptoms | Boolean values and protocol representation |
| Patient communication | Requests, responses and connection errors |
| BITalino management | Acquisition-related software functionality |
| Server validation | Authentication and malformed requests |
| Acquisition management | Start, data transmission and interruption |
| Concurrent connections | Simultaneous and gradual patient connections |
| Doctor communication | Authentication and clinical information retrieval |
| Clinical notes | Input validation and protocol communication |

All recorded automated tests passed without failures, errors or skipped tests.

Automated testing complements manual integration testing and physical hardware verification.

## 4. Minimum Required Acceptance Tests

The following acceptance tests correspond to the minimum verification scenarios defined in the final project requirements.

Status definitions:

- PASS: The expected behavior was observed in the documented test.
- OPERATIONAL: Successful functionality reported by the project team, with detailed experimental evidence not reproduced in this document.

| ID | Acceptance test | Verification method | Status |
|---|---|---|---|
| AT01 | Normal connection | Automated communication tests and manual PatientGUI connection | PASS |
| AT02 | BITalino acquisition | Software tests and physical hardware testing | OPERATIONAL |
| AT03 | Data submission | Symptom submission, SQLite verification and physiological acquisition testing | OPERATIONAL |
| AT04 | Two simultaneous patients | Multiple-patient automated tests | PASS |
| AT05 | Client disconnection | Automated disconnection and acquisition interruption tests | PASS |
| AT06 | Invalid patient input | Credential, symptom and physiological data validation tests | PASS |
| AT07 | BITalino disconnection | Manual communication failure and physical hardware testing | OPERATIONAL |
| AT08 | Server unavailable | Patient and Doctor communication tests | PASS |
| AT09 | Administrator shutdown | Manual confirmation and cancellation tests | PASS |
| AT10 | Application restart | Retrieval of previously stored patient information | PASS |
| AT11 | Multiple-patient data separation | Manual review of different patient histories | PASS |

The following sections describe the expected behavior, observed results and relevant limitations of each acceptance scenario.

## 5. Detailed Acceptance Test Results

### AT01 - Normal Connection

**Scenario:**

A patient connects to the Hospital Server, registers and authenticates.

**Expected result:**

- The server accepts the connection.
- Valid credentials are accepted.
- A monitoring session is created.
- The patient can access the available functionalities.

**Observed result:**

PatientGUI successfully connected to the Hospital Server on port 8080.

The test patient DemoPatient2 was successfully registered and authenticated.

Monitoring session 125 was created.

**Result: PASS.**

### AT02 - BITalino Acquisition

**Scenario:**

A patient connects BITalino and starts an ECG and EMG acquisition.

Acquisition configuration:

| Parameter | Value |
|---|---|
| ECG channel | A2, index 1 |
| EMG channel | A1, index 0 |
| Sampling frequency | 100 Hz |
| Block size | 500 samples per signal |
| Block duration | Approximately 5 seconds |
| Units | Raw ADC counts |
| Communication | Bluetooth |

**Expected result:**

- BITalino connects successfully.
- ECG and EMG samples are acquired.
- The Patient Application receives sample blocks.
- Physiological samples are transmitted to the server.
- The acquisition can be stopped normally.

**Observed result:**

Acquisition-related software functionality was tested successfully.

Physical BITalino testing was performed by a member of the project team. The project team reports that ECG and EMG acquisition, transmission and normal acquisition termination are operational.

Detailed physical acquisition measurements are not reproduced in this report.

**Result: OPERATIONAL.**

### AT03 - Data Submission and Storage

**Scenario:**

A patient submits symptoms and physiological measurements to the Hospital Server.

**Expected result:**

- Symptoms are stored in SQLite.
- Each submission is associated with the correct patient.
- The monitoring session identifier is recorded.
- A timestamp is recorded.
- Physiological samples are stored in the corresponding TXT recording file.
- Acquisition metadata is associated with the corresponding monitoring session.

**Observed result:**

A manual symptom submission was performed using PatientGUI and the test patient DemoPatient2.

The following record was verified directly in SQLite:

| Field | Observed value |
|---|---|
| Patient | DemoPatient2 |
| Session ID | 125 |
| Daytime sleepiness | true |
| Morning headache | false |
| Nighttime awakenings | true |
| Non-restorative sleep | false |
| Timestamp | 2026-11-25T18:29:55.717964 |

The stored values matched the submitted symptoms.

The acquisition metadata and corresponding TXT file were also verified during an interrupted acquisition.

Software tests cover physiological data transmission and acquisition management.

Successful physical physiological sample storage is reported by the project team.

In the final application structure, the default storage locations are:

- SQLite database: `Server/data/telemedicine.db`.
- Physiological recordings: `Server/data/acquisitions/`.

Storage configuration is centralized in the `StorageConfig` class.

**Results:**

- Symptom submission and storage: PASS.
- Acquisition metadata and file creation: PASS.
- Physical physiological sample storage: OPERATIONAL.

**Overall result: OPERATIONAL.**

### AT04 - Simultaneous Patient Connections

**Scenario:**

Multiple patients connect to the server simultaneously.

**Expected result:**

- At least two patients can connect independently.
- Each patient can authenticate.
- One connection does not prevent other connections.
- Client connections are managed independently.

**Verification method:**

Automated multiple-patient tests using an independent local test server and the real PatientHandler implementation.

**Observed result:**

- 10 simultaneous client connections were tested.
- 5 gradually established client connections were tested.
- Valid patient authentication requests were processed.

The test server automatically selects an available local port.

The production Hospital Server does not need to be started manually before executing these tests.

**Result: PASS.**

### AT05 - Unexpected Client Disconnection

**Scenario:**

A patient connection is closed during an active physiological acquisition without sending the normal acquisition termination or disconnection commands.

**Expected result:**

- The corresponding patient handler terminates safely.
- Connection resources are released.
- The active acquisition is handled as interrupted.
- The individual connection failure does not terminate the complete server.

**Observed result:**

The automated PatientHandler disconnection test completed successfully.

The server-side connection cleanup procedure handles interrupted acquisitions.

Interrupted acquisitions are recorded with the `INTERRUPTED` status.

**Result: PASS.**

### AT06 - Invalid Patient Input

**Scenario:**

A patient submits invalid credentials, malformed messages or invalid physiological information.

**Expected result:**

- Invalid requests are rejected.
- Invalid information is not accepted as valid data.
- The server continues operating.

Verification includes:

- Empty usernames.
- Empty passwords.
- Prohibited protocol delimiters.
- Symptoms submitted without authentication.
- Malformed symptom messages.
- Invalid Boolean symptom values.
- Acquisition requests without authentication.
- Invalid physiological sample values.

**Observed result:**

The automated validation tests passed.

Invalid input is handled through client-side and server-side validation.

**Result: PASS.**

### AT07 - BITalino Communication Failure

**Scenario:**

A physiological acquisition encounters a BITalino communication error.

**Expected result:**

- The error is detected.
- The patient is informed.
- The acquisition can be terminated safely.
- The acquisition is recorded as INTERRUPTED.
- The patient can continue using the application.

**Observed result:**

A manual test was performed on November 25, 2026, using PatientGUI and the test patient DemoPatient2.

The server initialized the acquisition successfully.

The application then reported:

`Acquisition error: The Computer lost communication`

The patient manually pressed Stop Acquisition.

The server returned:

`SIGNAL_END_ERROR`

The following acquisition metadata was verified directly in SQLite:

| Field | Observed value |
|---|---|
| Acquisition ID | 24 |
| Session ID | 125 |
| Patient | DemoPatient2 |
| Start time | 2026-11-25T18:34:51.783489 |
| End time | 2026-11-25T18:36:46.609053 |
| Status | INTERRUPTED |

The corresponding TXT recording file was:

`DemoPatient2_session125_20261125_183451_740.txt`

The recording contained patient identification, session identification, start time, end time and INTERRUPTED status.

No physiological samples were present in this particular recording because device communication failed before successful sample acquisition.

After stopping the failed acquisition, the patient successfully submitted symptoms again.

Physical device disconnection handling during acquisition is also reported as operational by the project team.

**Results:**

- Device communication failure detection: PASS.
- Interrupted acquisition finalization: PASS.
- Continued patient functionality: PASS.
- Physical device disconnection handling: OPERATIONAL.

**Overall result: OPERATIONAL.**

### AT08 - Server Unavailable

**Scenario:**

A patient or doctor attempts to communicate with an unavailable server or loses the server connection.

**Expected result:**

- The communication error is detected.
- The application handles the exception.
- The application does not terminate unexpectedly.
- The user is informed of the communication failure.

**Observed result:**

Automated Patient Client and Doctor Client tests verified communication error handling.

The graphical Patient Application provides manual reconnection after a detected server communication failure.

A new authentication is required when establishing a new authenticated session.

**Result: PASS.**

### AT09 - Administrator Shutdown

**Scenario:**

The administrator requests a controlled server shutdown while client connections are active.

**Expected result:**

- Administrator authentication is required.
- Invalid administrator credentials are rejected.
- The server reports the presence of active connections.
- Confirmation is requested before shutdown.
- The administrator can cancel the operation.
- Confirming the operation initiates controlled server termination.

**Observed result:**

Manual shutdown confirmation and cancellation tests were performed using the server interface.

The administrator could cancel the shutdown operation or confirm server termination.

Administrator authentication is configured using the `TELEMEDICINE_ADMIN_PASSWORD` environment variable.

**Result: PASS.**

### AT10 - Application Restart and Data Persistence

**Scenario:**

The Hospital Server is stopped and restarted after patient information has been stored.

**Expected result:**

- Previously stored patient accounts remain available.
- Previously stored symptoms can be retrieved.
- Monitoring sessions remain available.
- Acquisition metadata remains available.
- Clinical information can be retrieved by authorized doctors.

**Observed result:**

Previously stored patient information was successfully retrieved after restarting the Hospital Server.

The persistence mechanism retains structured information in SQLite and physiological recordings in individual TXT files.

The final implementation uses centralized storage configuration through `StorageConfig`.

The default storage directory is resolved from the application location rather than relying exclusively on the current working directory.

**Result: PASS.**

### AT11 - Multiple-Patient Data Separation

**Scenario:**

Different patients submit information to the Hospital Server and a doctor subsequently reviews their clinical histories.

**Expected result:**

- Patient information is associated with the correct patient.
- Monitoring sessions and acquisitions are associated with their corresponding patient.
- Different patient histories remain separated.
- Selecting another patient retrieves the corresponding information.

**Observed result:**

DoctorGUI was used to review the following test patients:

- DemoPatient.
- DemoPatient2.

Different symptom histories were displayed for the two patients.

The acquisition associated with DemoPatient2 was displayed when that patient was selected.

**Result: PASS for the tested patient histories.**

## 6. Server-Side Automated Validation

The PatientHandlerTest class was executed successfully with eight automated tests.

The tested scenarios include:

- Valid symptom submission.
- Symptoms without authentication.
- Malformed symptom messages.
- Invalid symptom values.
- Acquisition requests without authentication.
- Acquisition initialization after login.
- Invalid physiological samples.
- Unexpected disconnection during acquisition.

**Result: 8/8 tests passed.**

The MultiplePatientsTest class verifies concurrent and gradually established patient connections.

**Result: 2/2 tests passed.**

The complete Hospital Server automated test suite contains 10 tests.

**Overall result: 10/10 tests passed.**

## 7. Doctor Application Automated Tests

The Doctor Application contains two automated test classes:

| Test class | Tests passed |
|---|---:|
| DoctorTest | 9 |
| DoctorClientTest | 31 |
| **Total** | **40** |

The tests verify Doctor model validation, Doctor Client communication and input validation.

The tested functionality includes:

| Test area | Expected result |
|---|---|
| Doctor credentials | Invalid credentials are rejected |
| Authentication | Successful and unsuccessful authentication responses are handled correctly |
| Patient listing | Patient information is retrieved and processed |
| Clinical history | Symptoms and acquisition metadata are retrieved |
| Physiological recordings | Signal file responses are processed |
| Clinical notes | Note communication and invalid content are handled |
| Connection errors | Server unavailability and communication failures are handled |
| Disconnection | Client disconnection is handled correctly |

Doctor Client communication tests use controlled local server responses.

These tests complement integration testing with the actual Hospital Server.

**Result: 40/40 tests passed.**

## 8. Doctor Application Functional Tests

Manual integration testing was performed using ServerGUI and DoctorGUI on November 26, 2026.

### 8.1. Doctor Account Creation

**Scenario:**

An administrator creates a new doctor account.

**Expected result:**

- Administrator authentication is required.
- The doctor account is created.
- The doctor can subsequently authenticate.

**Observed result:**

The Create Doctor operation was accessed through ServerGUI.

The test account DemoDoctor was created.

DoctorGUI successfully authenticated using the new account.

**Result: PASS.**

### 8.2. Patient Listing and Selection

**Scenario:**

An authenticated doctor retrieves the patient list and selects a patient.

**Expected result:**

- Registered patients are available for selection.
- The doctor can retrieve the selected patient's information.

**Observed result:**

DoctorGUI displayed the available test patients.

DemoPatient and DemoPatient2 were selected and their corresponding information was retrieved.

**Result: PASS.**

### 8.3. Clinical History Retrieval

**Scenario:**

The doctor reviews previously stored symptoms and physiological acquisition metadata.

**Expected result:**

- Patient symptoms are displayed.
- Symptom timestamps are displayed.
- Acquisition identifiers and statuses are displayed.

**Observed result:**

DoctorGUI displayed the previous symptom submissions and interrupted acquisition 24 for DemoPatient2.

**Result: PASS.**

### 8.4. Clinical Note Creation

**Scenario:**

The doctor adds a clinical annotation to a selected patient.

**Expected result:**

- The note is associated with the selected patient.
- The doctor identifier and timestamp are recorded.
- The note is displayed in the patient history.
- Existing patient measurements remain unchanged.

**Observed result:**

A clinical note was added to DemoPatient2 using the DemoDoctor account.

Note content:

`Test note: Symptoms reviewed. Previous acquisition interrupted. Repeat physiological recording.`

The note appeared in the clinical history with the doctor identifier and timestamp.

The existing symptoms and acquisition metadata remained visible.

**Result: PASS.**

### 8.5. Real-Time Physician Monitoring

**Scenario:**

The doctor activates live monitoring for a selected patient.

**Expected result:**

- The monitoring functionality can be activated.
- The application requests active physiological data.
- ECG and EMG graphs display available samples.
- If no active acquisition exists, the graphs remain in a waiting state.
- Stopping physician monitoring does not terminate the patient's acquisition.

**Observed result:**

During the documented manual integration test, live monitoring was activated in DoctorGUI.

The Start Live Monitoring button became disabled and the Stop Live Monitoring button became enabled.

The selected patient did not have an active physiological acquisition.

The ECG and EMG graphs remained in a waiting state.

Live visualization during an active physiological acquisition is reported as operational by the project team.

The monitoring mechanism uses periodic requests to the Hospital Server.

**Results:**

- Monitoring activation: PASS.
- Behavior without an active acquisition: PASS.
- Live visualization of physiological samples: OPERATIONAL.

**Overall result: OPERATIONAL.**

### 8.6. Historical Physiological Recording Retrieval

**Scenario:**

An authenticated doctor selects a previously stored physiological acquisition.

**Expected result:**

- The corresponding acquisition is identified.
- The Hospital Server retrieves the associated TXT recording.
- The recording is transmitted to the Doctor Application.
- The doctor can review the available physiological information.
- The original recording remains unchanged.

**Observed result:**

Automated Doctor Client tests verify physiological recording retrieval against controlled server responses.

Historical physiological recording retrieval is reported as operational by the project team.

The Doctor Application retrieves recordings through the Hospital Server without directly accessing the server's file system.

**Result: OPERATIONAL.**

## 9. Protocol Verification

The system uses a custom text-based communication protocol over TCP sockets.

Patient protocol operations:

- REGISTER
- LOGIN
- SYMPTOMS
- SIGNAL_START
- SIGNAL_DATA
- SIGNAL_END
- SIGNAL_END_ERROR
- DISCONNECT

Doctor protocol operations:

- DOCTOR_LOGIN
- LIST_PATIENTS
- GET_SYMPTOMS
- GET_ACQUISITIONS
- GET_SIGNAL
- GET_NOTES
- ADD_NOTE
- GET_ACTIVE_SIGNAL
- DISCONNECT

The protocol uses:

- UTF-8 encoding.
- Newline-delimited messages.
- Pipe-separated fields.

Automated tests verify client requests, server responses, authentication, invalid input handling and communication failures.

The message formats, responses and error handling are documented in the [Communication Protocol](../technical/protocol.md).

The internal storage configuration is independent of the communication protocol.

## 10. Build and Executable Distribution Validation

The three applications are organized as independent Maven projects.

Each application has its own:

- Java source code.
- Automated test suite.
- Maven configuration.
- Dependencies.
- Executable distribution.
- Application documentation.

### 10.1. Independent Maven Builds

The applications can be compiled and packaged independently from the root directory of the repository.

```powershell
mvn -f Patient/pom.xml clean package
mvn -f Doctor/pom.xml clean package
mvn -f Server/pom.xml clean package
```

The Maven package phase executes the corresponding automated tests and generates the executable JAR.

| Application | Build result | Executable |
|---|---|---|
| Patient | BUILD SUCCESS | telemedicine-patient.jar |
| Doctor | BUILD SUCCESS | telemedicine-doctor.jar |
| Server | BUILD SUCCESS | telemedicine-server.jar |

### 10.2. Executable Distribution

The final runnable distributions are provided in the `executables/` directory.

```text
executables/
├── telemedicine-patient.jar
├── telemedicine-doctor.jar
└── telemedicine-server.jar
```

The executable JAR files were successfully launched independently.

Each executable includes the dependencies required by its corresponding application.

Java 21 is required to execute the applications.

Maven and IntelliJ IDEA are not required when using the precompiled executable distributions.

### 10.3. Graphical Application Execution

The Hospital Server is started first.

```powershell
$env:TELEMEDICINE_ADMIN_PASSWORD = "your_password"
java -jar executables/telemedicine-server.jar
```

The Patient Application is started in a separate terminal:

```powershell
java -jar executables/telemedicine-patient.jar
```

The Doctor Application is started in another terminal:

```powershell
java -jar executables/telemedicine-doctor.jar
```

The applications allow the corresponding server addresses and communication ports to be configured without modifying the source code.

### 10.4. Console Application Execution

The console versions can also be launched independently.

Hospital Server:

```powershell
$env:TELEMEDICINE_ADMIN_PASSWORD = "your_password"
java -cp executables/telemedicine-server.jar server.HospitalServer
```

Patient Application:

```powershell
java -cp executables/telemedicine-patient.jar patient.PatientApp
```

Doctor Application:

```powershell
java -cp executables/telemedicine-doctor.jar doctor.DoctorApp
```

### 10.5. Independent Network Communication

The applications communicate through TCP/IP sockets and do not require a shared Java process.

Patient and Doctor applications can connect to the Hospital Server using its configured IP address and corresponding communication port.

Independent network communication is reported as operational by the project team.

The specific network configuration used depends on the computers and network environment available during testing.

## 11. Persistent Storage Verification

The Hospital Server manages all persistent information.

The Patient and Doctor applications do not directly access the SQLite database or physiological recording files.

### 11.1. Default Storage Structure

Within the final repository, the default storage structure is:

```text
Server/
└── data/
    ├── telemedicine.db
    └── acquisitions/
        └── physiological recording files
```

The storage directory is created when required by the Hospital Server.

The acquisitions directory is created when physiological recording storage is required.

### 11.2. Storage Configuration

The `StorageConfig` class centralizes the default storage configuration.

The default locations can be overridden using Java system properties.

| Property | Purpose |
|---|---|
| telemedicine.data.directory | Defines the general storage directory |
| telemedicine.database.url | Overrides the SQLite JDBC connection URL |
| telemedicine.signals.directory | Overrides the physiological recording directory |

For example:

```powershell
java "-Dtelemedicine.data.directory=C:/TelemedicineData" -jar executables/telemedicine-server.jar
```

This configuration allows the storage location to be changed without modifying the Java source code.

### 11.3. Database Verification

The SQLite database contains the following tables:

- patients
- doctors
- sessions
- symptoms
- acquisitions
- notes

The persistence tests and manual functional tests verify patient registration, symptom storage, session management, acquisition metadata and clinical note storage.

Physiological recordings are associated with their corresponding acquisition through the stored recording file path.

New acquisition file paths are stored as absolute paths.

### 11.4. Storage Limitations

The SQLite database and physiological recording files must be preserved together.

Moving the storage directory may require updating previously stored absolute recording file paths.

Database files and private physiological recordings are excluded from the GitHub repository.

The database and storage directories are generated during application execution.

## 12. Reproducing the Tests

### 12.1. Automated Tests Using Maven

From the root directory of the repository, execute:

```powershell
mvn -f Patient/pom.xml clean test
mvn -f Doctor/pom.xml clean test
mvn -f Server/pom.xml clean test
```

Expected results:

| Application | Expected successful tests |
|---|---:|
| Patient | 46 |
| Doctor | 40 |
| Server | 10 |
| **Total** | **96** |

Maven Surefire generates individual test reports in:

```text
Patient/target/surefire-reports/
Doctor/target/surefire-reports/
Server/target/surefire-reports/
```

The automated network tests use local test servers where required.

The production Hospital Server does not need to be started manually before running the automated test suites.

### 12.2. Automated Tests Using IntelliJ IDEA

1. Open the repository in IntelliJ IDEA.
2. Verify that Java SDK 21 is configured.
3. Import the three Maven projects.
4. Allow the Maven dependencies to load.
5. Locate the `src/test/java` directory of the selected application.
6. Right-click the test directory.
7. Select Run Tests.
8. Verify the test execution results.
9. Repeat the procedure for the remaining applications.

### 12.3. Manual Functional Tests

The following procedure can be used to reproduce the main system integration scenarios:

1. Configure the `TELEMEDICINE_ADMIN_PASSWORD` environment variable.
2. Start the Hospital Server.
3. Configure the patient and doctor communication ports.
4. Start the Patient Application.
5. Configure the server address and patient communication port.
6. Register or authenticate a test patient.
7. Submit symptoms.
8. Connect BITalino and start an ECG and EMG acquisition.
9. Create a doctor account through the administrator interface.
10. Start the Doctor Application.
11. Configure the server address and doctor communication port.
12. Authenticate the doctor.
13. Select the test patient.
14. Review the patient history.
15. Activate live physiological monitoring.
16. Stop the physiological acquisition.
17. Retrieve the completed physiological recording.
18. Add a clinical note.
19. Connect a second patient and submit different information.
20. Verify that the patient histories remain separated.
21. Disconnect the clients.
22. Perform a controlled server shutdown.
23. Restart the Hospital Server.
24. Verify that previously stored information remains available.

Only synthetic or appropriately anonymized patient information should be used.

### 12.4. SQLite Verification

The following read-only commands can be executed from the root directory of the repository.

Verify registered patients:

```powershell
sqlite3 -readonly -line Server/data/telemedicine.db "SELECT username FROM patients;"
```

Verify stored symptoms:

```powershell
sqlite3 -readonly -line Server/data/telemedicine.db "SELECT * FROM symptoms ORDER BY id DESC LIMIT 5;"
```

Verify monitoring sessions:

```powershell
sqlite3 -readonly -line Server/data/telemedicine.db "SELECT * FROM sessions ORDER BY session_id DESC LIMIT 5;"
```

Verify physiological acquisitions:

```powershell
sqlite3 -readonly -line Server/data/telemedicine.db "SELECT * FROM acquisitions ORDER BY acquisition_id DESC LIMIT 5;"
```

Verify clinical notes:

```powershell
sqlite3 -readonly -line Server/data/telemedicine.db "SELECT * FROM notes;"
```

These commands require the SQLite command-line utility to be installed.

If a custom storage location has been configured, the database path must be adjusted accordingly.

### 12.5. Physiological Recording Verification

Physiological recording files can be inspected in the default acquisitions directory:

```powershell
Get-ChildItem Server/data/acquisitions/
```

The content of an individual recording can be inspected using:

```powershell
Get-Content "Server/data/acquisitions/recording_filename.txt"
```

The recording filename must be replaced with the actual generated filename.

The recording information should be consistent with the corresponding acquisition metadata stored in SQLite.

## 13. Known Limitations

The current implementation has the following limitations:

- Physiological samples are stored as raw ADC counts.
- Communication uses plain TCP without TLS.
- Patient passwords are stored in plaintext.
- Doctor passwords are stored using unsalted SHA-256.
- BITalino errors may require manual acquisition stopping.
- Reconnection requires manual authentication.
- Interrupted acquisitions are not automatically resumed.
- Physician monitoring uses periodic polling.
- Physiological samples are transmitted in blocks, introducing acquisition and visualization delays.
- Concurrent doctor requests share a client connection without explicit request synchronization.
- TXT and SQLite finalization are separate operations.
- Moving physiological recording files may require updating their absolute paths in SQLite.
- Automated communication tests using controlled local servers do not replace complete hardware and integration testing.

The system is an academic prototype.

These limitations must be considered when interpreting the test results and evaluating the system's suitability for real clinical environments.

## 14. Final Verification Summary

| Verification area | Status |
|---|---|
| Patient automated tests | 46/46 PASS |
| Doctor automated tests | 40/40 PASS |
| Server automated tests | 10/10 PASS |
| Total automated tests | 96/96 PASS |
| Patient registration and authentication | PASS |
| Symptom submission and storage | PASS |
| Physical BITalino acquisition | OPERATIONAL |
| Physiological sample transmission and storage | OPERATIONAL |
| Concurrent patient connections | PASS |
| Invalid input handling | PASS |
| Client disconnection handling | PASS |
| BITalino communication failure handling | PASS |
| Physical BITalino disconnection handling | OPERATIONAL |
| Administrator authentication and shutdown | PASS |
| Database persistence | PASS |
| Patient data separation | PASS |
| Doctor account creation | PASS |
| Doctor authentication | PASS |
| Clinical history retrieval | PASS |
| Clinical note creation | PASS |
| Historical physiological recording retrieval | OPERATIONAL |
| Live physician monitoring without active acquisition | PASS |
| Live physician monitoring with physiological samples | OPERATIONAL |
| Independent network communication | OPERATIONAL |
| Independent Maven builds | PASS |
| Executable JAR generation and launch | PASS |

The system has been evaluated through automated testing, manual functional verification and physical BITalino testing performed by the project team.

The recorded automated test results confirm that all 96 tests passed without failures, errors or skipped tests.

The three independent applications have been successfully compiled, packaged and launched.

The project team reports that the implemented mandatory system functionalities and Doctor Application extensions are operational.

The detailed observations included in this report provide evidence of the tested scenarios. Functionalities reported as operational without detailed experimental records are identified separately.

The system is an educational telemedicine prototype and is not intended for clinical diagnosis, treatment or production deployment.

## 15. Related Documentation

- [General README](../../README.md)
- [Patient README](../../Patient/README.md)
- [Doctor README](../../Doctor/README.md)
- [Server README](../../Server/README.md)
- [Patient User Manual](../../Patient/docs/patient-user-manual.md)
- [Doctor User Manual](../../Doctor/docs/doctor-user-manual.md)
- [Administrator User Manual](../../Server/docs/admin-user-manual.md)
- [Project Goals](../technical/project-goals.md)
- [Expected Functionality](../technical/expected-functionality.md)
- [Communication Protocol](../technical/protocol.md)
- [Signal Justification](../technical/signal-justification.md)
- [System Diagrams](../diagrams/)


# Hospital Server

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

The Hospital Server is the central component of the OSA Telemedicine System.

It manages communication between the Patient and Doctor applications and is responsible for authentication, concurrent client connections, monitoring session management, physiological data storage and clinical information retrieval.

The Hospital Server also provides an administrator interface for server configuration, doctor account creation, activity monitoring and controlled shutdown.

It is one of the three independent applications of the system:

- Patient Application.
- Doctor Application.
- Hospital Server.

Both graphical and console administrator interfaces are available.

This project is an educational prototype and is not intended for clinical diagnosis or treatment.

## 2. Main Functionalities

- Patient registration and authentication.
- Doctor authentication.
- Administrator-controlled doctor account creation.
- Automatic patient monitoring session management.
- Reception and storage of OSA-related symptoms.
- Reception and storage of ECG and EMG samples.
- Physiological acquisition status management.
- Retrieval of stored clinical information.
- Retrieval of physiological recordings.
- Clinical note creation and retrieval.
- Support for remote physiological monitoring.
- Concurrent patient and doctor connections.
- Handling of unexpected client disconnections.
- Centralized persistent storage.
- Administrator-controlled server shutdown.

## 3. Architecture and Communication

The Hospital Server uses a multithreaded TCP architecture.

Two separate communication ports are used:

| Client application | Default port |
|---|---|
| Patient Application | 8080 |
| Doctor Application | 8081 |

Both communication ports are configurable before starting the server.

The selected ports must:

- Be different.
- Be available.
- Be within the range of 1 to 65535.

Incoming patient connections are managed by `PatientHandler`.

Incoming doctor connections are managed by `DoctorHandler`.

Each client connection is handled independently, allowing multiple patients and doctors to communicate with the server simultaneously.

An individual client disconnection should not terminate the Hospital Server or interrupt other connected clients.

Communication is based on the custom text-based protocol of the project:

- UTF-8 encoding.
- Newline-delimited messages.
- Pipe-separated fields.
- Request-response communication.

The complete specification is available in the [Communication Protocol](../docs/technical/protocol.md).

The Patient and Doctor applications communicate exclusively with the Hospital Server through TCP connections and do not directly access the database or physiological recording files.

## 4. Data Persistence

The Hospital Server implements a hybrid persistence model combining a relational SQLite database and physiological recording files.

Structured clinical information is stored in SQLite, while physiological signal samples are stored in individual TXT files.

Storage configuration is centralized in the `StorageConfig` class.

### 4.1. Default Storage Location

When running the Hospital Server within the project repository, the default storage structure is:

```text
Server/
└── data/
    ├── telemedicine.db
    └── acquisitions/
        └── <username>_session<sessionId>_<timestamp>.txt
```

The data directory and database file are created automatically during database initialization if they do not already exist.

The acquisitions directory is created when the first physiological recording is initialized.

The default storage location is resolved from the application location rather than the current working directory.

Therefore, the same default storage location is used when running the application:

- From IntelliJ IDEA within the repository.
- From the JAR generated in `Server/target/`.
- From the precompiled JAR in `executables/`.

When the server JAR is distributed independently of the repository and no Server Maven project can be located, a `data` directory next to the executable JAR is used by default.

### 4.2. SQLite Database

The default database file within the repository is:

`Server/data/telemedicine.db`

Database operations are managed by the `DatabaseManager` class using SQLite JDBC.

The SQLite database is embedded within the server application and does not require a separate database server installation.

Database connections enable foreign key enforcement and configure a busy timeout of 10 seconds.

The following tables are automatically initialized:

| Table | Purpose |
|---|---|
| `patients` | Patient accounts |
| `doctors` | Doctor accounts |
| `sessions` | Patient monitoring sessions |
| `symptoms` | Patient-reported symptoms |
| `acquisitions` | Physiological acquisition metadata and recording file paths |
| `notes` | Clinical notes |

Existing database tables and stored information are preserved between server executions, provided that the same database file is used.

Patient and Doctor applications never establish direct JDBC connections to this database.

All database operations are managed internally by the Hospital Server.

### 4.3. Physiological Recording Files

Physiological recording files are managed by the `PhysiologicalFileManager` class.

The default recording directory within the repository is:

`Server/data/acquisitions/`

ECG and EMG samples are stored in individual TXT files.

Each recording file follows the naming convention:

`<username>_session<sessionId>_<timestamp>.txt`

Physiological recording files contain:

- Patient identification.
- Monitoring session identifier.
- Acquisition start time.
- ECG and EMG samples.
- Acquisition end time and final status after finalization.

The SQLite database stores the corresponding acquisition metadata and absolute recording file paths for new acquisitions.

The following acquisition statuses are supported:

| Status | Description |
|---|---|
| ACTIVE | The acquisition has been initialized and has not yet been finalized. |
| COMPLETED | The acquisition was finalized successfully without a recorded signal error. |
| INTERRUPTED | The acquisition ended due to an error or unexpected interruption. |

Physiological samples are stored as raw ADC counts.

For further information, see the [Signal Justification](../docs/technical/signal-justification.md).

### 4.4. Custom Storage Configuration

The storage location can be customized using Java system properties.

| Property | Purpose |
|---|---|
| `telemedicine.data.directory` | Overrides the main data directory. |
| `telemedicine.database.url` | Overrides the default SQLite JDBC URL. |
| `telemedicine.signals.directory` | Overrides the default physiological recording directory. |

For example, to configure a custom data directory using Windows PowerShell:

```powershell
java "-Dtelemedicine.data.directory=C:/TelemedicineData" -jar executables/telemedicine-server.jar
```

The resulting storage structure is:

```text
C:/TelemedicineData/
├── telemedicine.db
└── acquisitions/
```

Unless individually overridden, both the SQLite database and physiological recording files are stored within the configured data directory.

The individual database and signal directory properties take precedence over the main data directory configuration.

For example, the SQLite database URL can be configured independently:

```powershell
java "-Dtelemedicine.database.url=jdbc:sqlite:C:/TelemedicineData/telemedicine.db" -jar executables/telemedicine-server.jar
```

The parent directory of a custom database file must already exist and be writable.

Absolute paths are recommended when configuring custom storage locations.

These configuration properties allow storage locations to be modified without changing the source code.

### 4.5. Data Persistence and Backup

The database and associated physiological recording files must be retained together to preserve access to previously stored patient information.

The administrator should maintain a consistent storage configuration between server executions.

Since new acquisition file paths are stored as absolute paths, moving existing recordings to another location or computer may require updating their corresponding database references.

Changing the storage configuration does not automatically migrate existing data.

The server should be stopped before performing manual backups or modifying stored files.

Runtime data generated in the default repository storage directory is excluded from Git through the `.gitignore` configuration.

## 5. Requirements

### Software

- Java 21 for execution.
- JDK 21 for development and compilation.
- Apache Maven 3.9.x recommended for building and testing.
- IntelliJ IDEA or another Maven-compatible IDE (optional).
- Two different and available TCP communication ports.
- Permission to create and modify the configured storage directories and files.
- The `TELEMEDICINE_ADMIN_PASSWORD` environment variable.

### Maven Dependencies

| Dependency | Version | Purpose |
|---|---|---|
| SQLite JDBC | 3.50.3.0 | SQLite database connectivity |
| JUnit Jupiter | 5.11.0 | Automated testing |
| Apache Commons Lang | 3.19.0 | Java utility library |

All dependencies are defined in `pom.xml` and downloaded automatically by Maven.

The precompiled executable JAR includes the required runtime dependencies.

A separate SQLite server installation is not required.

### Hardware

The Hospital Server does not require a BITalino device, ECG or EMG sensors, or Bluetooth connectivity to BITalino.

Physical physiological acquisition is performed exclusively by the Patient Application.

## 6. How to Run

All commands below must be executed from the root directory of the repository.

### 6.1. Administrator Password Configuration

The administrator password is obtained from the following environment variable:

`TELEMEDICINE_ADMIN_PASSWORD`

The variable must be configured before starting the Hospital Server.

To configure it using Windows PowerShell:

```powershell
$env:TELEMEDICINE_ADMIN_PASSWORD = "your_password"
```

Replace `your_password` with the desired administrator password.

The Hospital Server must be launched from the same PowerShell session.

To configure the environment variable in IntelliJ IDEA:

1. Open **Run > Edit Configurations**.
2. Select the `ServerGUI` or `HospitalServer` run configuration.
3. Locate the **Environment variables** field.
4. Add `TELEMEDICINE_ADMIN_PASSWORD=<administrator_password>`.
5. Replace the placeholder with the desired administrator password.
6. Save the configuration.

The environment variable must be configured separately for each relevant run configuration.

If the environment variable is missing or empty, the server reports a configuration error and cannot start normally.

The administrator password must not be committed to the Git repository.

### 6.2. Running the Executable JAR

**Graphical interface (recommended)**

```powershell
java -jar executables/telemedicine-server.jar
```

**Console interface**

```powershell
java -cp executables/telemedicine-server.jar server.HospitalServer
```

Both interfaces are included in the same executable JAR.

Maven and IntelliJ IDEA are not required to run the precompiled application.

### 6.3. Building from Source

To compile the application, execute its automated tests and generate the executable JAR:

```powershell
mvn -f Server/pom.xml clean package
```

The executable JAR is generated at:

`Server/target/telemedicine-server.jar`

To update the executable distribution using Windows PowerShell:

```powershell
Copy-Item Server/target/telemedicine-server.jar executables/ -Force
```

### 6.4. Running from IntelliJ IDEA

Open `Server/pom.xml` as an independent Maven project and run the corresponding main class.

| Interface | Main class |
|---|---|
| Hospital Server GUI | `server.ServerGUI` |
| Hospital Server Console | `server.HospitalServer` |

Ensure that the administrator environment variable has been configured.

### 6.5. Starting the Server

1. Configure the administrator password.
2. Launch the Hospital Server.
3. Configure the patient and doctor communication ports.
4. Start the server.
5. Verify successful database initialization.
6. Verify that both communication ports are listening.

The Hospital Server is now ready to accept patient and doctor connections.

Use `localhost` for clients running on the same computer.

Clients running on other computers must use the IP address of the computer running the Hospital Server and the corresponding configured communication port.

### 6.6. Creating Doctor Accounts

Doctor accounts must be created by an authorized administrator.

**Graphical interface**

1. Click **Create Doctor**.
2. Enter the administrator password.
3. Enter the new doctor's username and password.
4. Confirm the account creation.

**Console interface**

Enter:

`createdoctor`

Follow the instructions displayed in the console.

Doctor credentials cannot be empty or contain the `|` character.

### 6.7. Controlled Server Shutdown

**Graphical interface**

1. Click **Shutdown Server**.
2. Enter the administrator password.
3. Review the active client information.
4. Confirm or cancel the shutdown.

**Console interface**

Enter:

`shutdown`

Enter the administrator password and confirm the shutdown if active connections are reported.

Whenever possible, active physiological acquisitions should be completed and clients should disconnect normally before the server is stopped.

Full instructions and troubleshooting are available in the [Administrator User Manual](docs/admin-user-manual.md).

## 7. Handling of Interruptions

The Hospital Server is designed to manage unexpected client disconnections without terminating other active connections.

If a patient unexpectedly disconnects during a physiological acquisition, the server attempts to:

1. Finalize the physiological recording.
2. Record the acquisition end time.
3. Mark the acquisition as INTERRUPTED.
4. Finalize the monitoring session.
5. Release the corresponding connection resources.

Previously received physiological samples are retained when recording finalization succeeds.

The server does not need to be restarted following an individual client disconnection.

## 8. Module Structure

The Hospital Server is an independent Maven project containing its own source code, dependencies, automated tests and documentation.

```text
Server/
├── pom.xml
├── README.md
├── docs/
│   ├── admin-user-manual.md
│   └── images/
├── data/
│   ├── telemedicine.db
│   └── acquisitions/
└── src/
    ├── main/
    │   └── java/
    │       └── server/
    │           ├── ServerGUI.java
    │           ├── HospitalServer.java
    │           ├── database/
    │           │   └── DatabaseManager.java
    │           ├── models/
    │           ├── network/
    │           │   ├── PatientHandler.java
    │           │   └── DoctorHandler.java
    │           └── storage/
    │               ├── StorageConfig.java
    │               └── PhysiologicalFileManager.java
    └── test/
        └── java/
            └── server/
```

The `data/` directory is generated at runtime and is excluded from the Git repository.

The main software components are:

| Component | Responsibility |
|---|---|
| `ServerGUI` | Graphical administrator interface |
| `HospitalServer` | Server startup, console administration and connection management |
| `PatientHandler` | Processing of patient connections and requests |
| `DoctorHandler` | Processing of doctor connections and requests |
| `DatabaseManager` | SQLite database operations |
| `PhysiologicalFileManager` | Physiological recording file management |
| `StorageConfig` | Centralized storage path configuration |
| `server.models` | Server-side data models |

The application can be compiled independently of the Patient and Doctor source code.

## 9. Testing

The Hospital Server includes automated JUnit 5 tests covering:

- Server-side request validation.
- Patient communication handling.
- Physiological acquisition initialization.
- Invalid physiological data handling.
- Unexpected patient disconnections.
- Concurrent patient connections.

Tests can be executed independently using:

```powershell
mvn -f Server/pom.xml clean test
```

Alternatively, automated tests can be executed directly from IntelliJ IDEA.

The storage configuration supports custom database and recording paths, allowing integration tests to use isolated test data.

Further information is available in the [Test Evidence](../docs/testing/test-evidence.md).

Complete system communication, real physiological acquisitions, data persistence and controlled server shutdown must also be validated through integration and acceptance tests.

## 10. Current Limitations

- The application is an educational prototype.
- TCP communication is not encrypted using TLS.
- Patient passwords are stored in plaintext.
- Doctor passwords are stored using unsalted SHA-256.
- Password storage requires further security improvements.
- Physiological signals are represented as raw ADC counts.
- Individual physiological samples do not include independent timestamps.
- SQLite and physiological file operations are separate and may become inconsistent if a storage operation fails.
- Physiological signal messages are not individually acknowledged.
- Live physician monitoring retrieves physiological recording data through periodic requests.
- Moving existing physiological recording files may require updating their stored database paths.
- The system does not automatically diagnose OSA.

## 11. Data Protection

The Hospital Server manages potentially sensitive patient and physiological information.

The default runtime data directory, `Server/data/`, is excluded from the Git repository.

The administrator is responsible for protecting the configured database and physiological recording files.

The following information must not be committed to the GitHub repository:

- Administrator passwords.
- Patient or doctor credentials.
- SQLite databases containing private information.
- Private physiological recording files.
- Personal patient information.

Only synthetic or appropriately anonymized data should be used for testing and demonstrations.

Volunteer physiological recordings should only be collected with appropriate consent.

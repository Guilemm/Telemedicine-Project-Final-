
# Administrator User Manual – OSA Telemedicine System

## 1. Purpose

The Administrator Application allows authorized administrators to configure, start, monitor and safely stop the Hospital Server of the OSA Telemedicine System.

The Hospital Server is responsible for:

- Managing patient and doctor connections.
- Authenticating users.
- Managing patient monitoring sessions.
- Storing reported symptoms and physiological recordings.
- Supporting concurrent client connections.
- Providing doctors with access to patient information.
- Managing clinical notes.
- Supporting remote physiological monitoring.

The administrator is also responsible for creating doctor accounts and managing server operations.

## 2. System Requirements

Before starting the Hospital Server, ensure that:

- Java 21 is installed.
- The server has permission to create and modify its data directory, database and physiological recording files.
- Two different TCP communication ports are available for patient and doctor connections.
- The administrator password environment variable is configured.
- A network connection is available if clients connect from other computers.

The executable JAR includes all required runtime dependencies, including SQLite JDBC.

Maven and IntelliJ IDEA are not required when running the precompiled application.

The Hospital Server does not require a BITalino device.

### 2.1. Administrator Password Configuration

The administrator password is obtained from the following environment variable:

`TELEMEDICINE_ADMIN_PASSWORD`

This variable must be configured before starting the Hospital Server.

**Configuration when running the executable JAR**

To configure the environment variable using Windows PowerShell, execute:

```powershell
$env:TELEMEDICINE_ADMIN_PASSWORD = "your_password"
```

Replace `your_password` with the desired administrator password.

The server must be launched from the same PowerShell session in which the environment variable has been configured.

**Configuration when running from IntelliJ IDEA**

1. Open IntelliJ IDEA.
2. Select **Run > Edit Configurations**.
3. Select the `ServerGUI` or `HospitalServer` run configuration.
4. Locate the **Environment variables** field.
5. Add the following variable:

   `TELEMEDICINE_ADMIN_PASSWORD=<administrator_password>`

6. Replace the placeholder with the desired administrator password.
7. Save the configuration.

The environment variable must be configured separately for each relevant run configuration.

If the variable is missing or empty, the server reports a configuration error and cannot start normally.

The administrator password must not be included directly in the source code or committed to the Git repository.

![img.png](images/img.png)

## 3. Starting the Application

Two administrator interfaces are available:

| Interface | Main class |
|---|---|
| Graphical User Interface | `server.ServerGUI` |
| Console Application | `server.HospitalServer` |

The graphical interface is recommended for general administration and server activity monitoring.

### 3.1. Running the Executable JAR

The precompiled Hospital Server is available in the `executables/` directory.

After configuring the administrator password, run one of the following commands from the root directory of the repository.

**Graphical User Interface**

```bash
java -jar executables/telemedicine-server.jar
```

**Console Application**

```bash
java -cp executables/telemedicine-server.jar server.HospitalServer
```

Both interfaces are included in the same executable JAR.

### 3.2. Running from IntelliJ IDEA

Alternatively, open the Server Maven project in IntelliJ IDEA and run the corresponding main class after configuring the administrator environment variable.

### 3.3. Communication Port Configuration

The default communication ports are:

| Connection type | Default port |
|---|---|
| Patient connections | 8080 |
| Doctor connections | 8081 |

Both ports can be configured by the administrator before starting the Hospital Server.

The selected ports must be different, available and within the range of 1 to 65535.

Only one server instance should use the same communication ports at a time.

## 4. Graphical User Interface

### 4.1. Starting the Hospital Server

1. Launch the graphical Server Application.
2. Verify that the administrator environment variable has been configured.
3. Enter the desired patient and doctor communication ports or leave the default values (8080 and 8081).
4. Click **Start Server**.
5. Verify that database initialization is successful.
6. Check the activity log to confirm that both communication ports are listening for incoming connections.

The port configuration fields are disabled while the server is running.

Once the server is running, patients and doctors can connect using their respective applications and the configured communication ports.

The graphical interface displays the server status, the number of active connections, the communication port configuration and the server activity log.

![img_1.png](images/img_1.png)

![img_2.png](images/img_2.png)

### 4.2. Monitoring Client Connections

The Hospital Server supports multiple simultaneous patient and doctor connections.

The **Active Connections** indicator displays the total number of currently connected clients, including both patients and doctors.

Each client connection is processed independently.

An individual client disconnection should not terminate the Hospital Server or interrupt other connected users.

The administrator can monitor incoming connections and disconnections through the server activity log.

### 4.3. Creating Doctor Accounts

Doctors cannot register independently through the Doctor Application. Their accounts must be created by an authorized administrator.

To create a doctor account:

1. Ensure that the Hospital Server is running.
2. Click **Create Doctor**.
3. Enter the administrator password.
4. Enter the new doctor's username.
5. Enter the new doctor's password.
6. Confirm the account creation.
7. Verify that the account was created successfully.

The username must not already be registered as a doctor account.

Doctor usernames and passwords must not be empty or contain the `|` character.

Once the account has been created, the doctor can authenticate using either `DoctorGUI` or `DoctorApp`.

Doctor credentials should only be provided to the intended authorized user.

![img_3.png](images/img_3.png)

![img_4.png](images/img_4.png)

### 4.4. Monitoring Server Activity

The graphical interface provides an activity log that allows the administrator to monitor server operations.

Relevant events include:

- Server startup.
- Database initialization.
- Patient and doctor connections.
- User authentication.
- Monitoring session creation.
- Symptom submissions.
- Physiological acquisition initialization.
- Physiological acquisition completion or interruption.
- Clinical information requests.
- Clinical note operations.
- Client disconnections.
- Communication errors.
- Administrator operations.

The activity log is useful for monitoring system behavior, troubleshooting communication problems and identifying unexpected interruptions.

![img_5.png](images/img_5.png)

### 4.5. Database and Physiological Storage

The Hospital Server is responsible for the persistent storage of patient information, monitoring sessions, reported symptoms, physiological recordings and clinical notes.

Patient and Doctor applications do not access the SQLite database or physiological recording files directly. All requests are transmitted to the Hospital Server through TCP connections.

Storage configuration is centralized in the `StorageConfig` class.

#### Default Storage Location

When running the application within the project repository, the default storage structure is:

```text
Server/
└── data/
    ├── telemedicine.db
    └── acquisitions/
        ├── acquisition_1.txt
        └── acquisition_2.txt
```

The Hospital Server automatically initializes the required SQLite database tables and creates the necessary storage directories.

The database file is created automatically during database initialization if it does not already exist.

The acquisitions directory is created when the first physiological recording is initialized.

The default storage location is resolved from the application location rather than the current working directory.

Therefore, when running the Server Application from IntelliJ IDEA, the `Server/target/` directory or the `executables/` directory within the repository, the same default storage location is used.

When the server JAR is distributed independently of the project repository and no Server Maven project can be located, a `data` directory next to the executable JAR is used by default.

#### SQLite Database

The database file is:

`Server/data/telemedicine.db`

The database contains the following tables:

| Table | Purpose |
|---|---|
| `patients` | Patient accounts |
| `doctors` | Doctor accounts |
| `sessions` | Patient monitoring sessions |
| `symptoms` | Patient-reported symptoms |
| `acquisitions` | Physiological acquisition metadata |
| `notes` | Clinical notes |

Existing database tables and stored information are preserved when the server is restarted, provided that the same database file is used.

The SQLite database is managed internally by the Hospital Server and does not require a separate database server installation.

#### Physiological Recording Files

ECG and EMG samples are stored in individual TXT recording files within the acquisitions directory:

`Server/data/acquisitions/`

The recording file naming convention is:

`<username>_session<sessionId>_<timestamp>.txt`

Each recording contains patient and session information, acquisition timestamps, physiological signal samples and the final acquisition status.

The database stores the corresponding acquisition metadata and absolute recording file paths for new acquisitions.

Physiological acquisitions may have the following statuses:

| Status | Description |
|---|---|
| ACTIVE | The acquisition has been initialized and has not yet been finalized. |
| COMPLETED | The acquisition was finalized successfully without a recorded signal error. |
| INTERRUPTED | The acquisition ended due to an error or unexpected interruption. |

The database and physiological recording files must be retained together to preserve access to stored patient information.

#### Custom Storage Configuration

The administrator can customize the storage location using the following Java system properties:

| Property | Purpose |
|---|---|
| `telemedicine.data.directory` | Configures the main data directory. |
| `telemedicine.database.url` | Overrides the default SQLite database URL. |
| `telemedicine.signals.directory` | Overrides the default physiological recordings directory. |

For example, to use a custom data directory, execute the following command from the root directory of the repository:

```powershell
java "-Dtelemedicine.data.directory=C:/TelemedicineData" -jar executables/telemedicine-server.jar
```

The database and acquisitions directory will then be located within the configured data directory unless their individual properties have also been specified.

The individual database and signal directory properties take precedence over the main data directory configuration.

Absolute paths are recommended when configuring custom storage locations to avoid dependencies on the current working directory.

When specifying a custom SQLite database URL, ensure that its parent directory already exists and is writable.

#### Data Persistence and Protection

The administrator should preserve the database and physiological recording files between server executions.

Since new acquisition file paths are stored as absolute paths, moving existing recordings to another location may require updating their corresponding database references.

Changing the storage configuration does not automatically migrate existing data.

The administrator should avoid manually modifying database records or physiological files during normal server operation.

The server must be stopped before performing manual backups or modifying stored files.

Runtime data generated in the default repository storage directory is excluded from Git through the `.gitignore` configuration.

Private patient information, database files and physiological recordings must not be committed to the Git repository.

### 4.6. Managing Unexpected Client Disconnections

If a patient unexpectedly loses the connection to the Hospital Server during an active physiological acquisition, the server attempts to:

1. Finalize the physiological recording.
2. Record the acquisition end time.
3. Mark the acquisition as INTERRUPTED.
4. Finalize the monitoring session.
5. Release the connection resources.

Previously received physiological samples are retained when recording finalization succeeds.

The administrator can review the activity log to identify the interruption.

An interrupted client connection should not require restarting the Hospital Server.

### 4.7. Controlled Server Shutdown

The Hospital Server provides an administrator-controlled shutdown procedure.

To stop the server:

1. Click **Shutdown Server**.
2. Enter the administrator password.
3. Review the active client information.
4. If active clients are reported, confirm or cancel the shutdown.
5. Verify that the server application has terminated.

If the administrator password is incorrect, the shutdown request is rejected and the server continues running.

If active clients are connected, the administrator must explicitly confirm the shutdown.

Whenever possible, patients should finish their physiological acquisitions and all clients should disconnect normally before the server is stopped.

Forcing a shutdown while physiological acquisitions are active may interrupt recordings.

![img_6.png](images/img_6.png)

![img_8.png](images/img_8.png)

## 5. Console Application

The Hospital Server can also be operated through a text-based interface.

To start the console application:

1. Configure the administrator password environment variable.
2. Launch the console interface using the executable JAR or run the `HospitalServer` class from IntelliJ IDEA.
3. Enter the desired patient communication port.
4. Enter the desired doctor communication port.
5. Verify that database initialization is successful.
6. Verify that both communication ports are listening.
7. Monitor server activity through the console.

Press Enter without entering a port number to use the corresponding default value (8080 for patients and 8081 for doctors).

The console provides the following administrator commands:

| Command | Functionality |
|---|---|
| `createdoctor` | Create a new doctor account. |
| `shutdown` | Request controlled server shutdown. |

### 5.1. Creating a Doctor Account

To create a doctor account, enter:

`createdoctor`

The application requests:

1. Administrator password.
2. Doctor username.
3. Doctor password.

After entering the requested information, verify the account creation result displayed in the console.

If the administrator password is incorrect, the operation is rejected.

### 5.2. Shutting Down the Server

To request server shutdown, enter:

`shutdown`

Enter the administrator password when requested.

If active clients are connected, the application requests additional confirmation:

- Enter `y` to confirm the shutdown.
- Enter `n` to cancel the shutdown.

If shutdown is cancelled, the Hospital Server remains operational.

If shutdown is confirmed, the listening server sockets are closed and the server application terminates.

![img_9.png](images/img_9.png)

## 6. Troubleshooting

| Problem | Recommended action |
|---|---|
| Server does not start | Verify Java 21, environment variables, storage permissions and project dependencies if running from source. |
| Administrator password is not configured | Configure TELEMEDICINE_ADMIN_PASSWORD in the terminal or selected IDE run configuration. |
| Administrator password is rejected | Verify that the entered password matches the configured environment variable. |
| Invalid port number | Enter an integer between 1 and 65535. |
| Identical communication ports | Select different ports for patient and doctor connections. |
| Port already in use | Select another port or stop the application using it. |
| Patient cannot connect | Verify server status, IP address, network connection and the configured patient port. |
| Doctor cannot connect | Verify server status, IP address, network connection and the configured doctor port. |
| Doctor authentication fails | Verify that the doctor account exists and that the credentials are correct. |
| Doctor account creation fails | Verify administrator authentication, credential validity and username availability. |
| Database initialization fails | Verify the configured data directory, database URL and filesystem permissions. |
| Previously stored data is unavailable | Verify that the server is using the same database file and storage configuration as before. |
| Physiological recording cannot be created | Verify the configured acquisitions directory and its write permissions. |
| Physiological acquisition interrupted | Review the activity log, acquisition status and recording file. |
| Physiological recording unavailable | Verify that the TXT file exists and corresponds to the stored database path. |
| Live doctor monitoring displays no samples | Verify that the selected patient has an active acquisition and is transmitting samples. |

After modifying the administrator environment variable or storage configuration, restart the server using the updated configuration.

## 7. Recommended Administrator Workflow

1. Configure the administrator environment variable.
2. Verify the default storage location or configure a custom data directory if required.
3. Select the patient and doctor communication ports and verify their availability.
4. Start the Hospital Server.
5. Verify database initialization.
6. Verify that both communication ports are listening.
7. Create doctor accounts if required.
8. Monitor client connections and server activity.
9. Wait for active physiological acquisitions to finish whenever possible.
10. Request controlled server shutdown.
11. Authenticate as administrator.
12. Review the active client information.
13. Confirm or cancel the shutdown.

## 8. Operational Considerations

- Configure the `TELEMEDICINE_ADMIN_PASSWORD` environment variable before starting the Hospital Server.
- Ensure that the selected patient and doctor communication ports are different and available.
- Run only one server instance at a time when using the same communication ports or storage files.
- Provide patients and doctors with the corresponding server IP address and configured communication port.
- Restart the server to modify its communication ports.
- Restart the application after modifying the administrator environment variable or storage configuration.
- Maintain a consistent storage configuration between server executions.
- Preserve the SQLite database and its associated physiological recording files together.
- Stop the server before performing manual backups or modifying stored files.
- Preserve recording file paths when migrating existing data.
- Do not commit databases or private physiological recordings to the Git repository.
- Finish active physiological acquisitions before shutting down the server whenever possible.
- Use the administrator shutdown functionality instead of forcibly terminating the application.

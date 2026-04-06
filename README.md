# Food2Go - Android Application

Food2Go is a native Android application designed to provide a premium, DoorDash-inspired food delivery and ordering experience. This project serves as a comprehensive example of modern mobile system design principles, maintaining full feature parity with progressive web prototypes.

## System Design & Features

The architecture of Food2Go is structured to seamlessly manage complex state flows inherent in modern e-commerce applications:

*   **User Account Management**: Modular profile workflows handling authentication states and persistent user data.
*   **Persistent Cart Architecture**: Robust state management for the shopping cart across multiple UI fragments and activities. 
*   **Secure Checkout Flow**: A structured, multi-step transaction funnel ensuring reliable order confirmation.
*   **Order-Specific Feedback**: Granular tracking mechanisms that allow users to leave context-aware reviews for individual past orders.

### System Data Flow Diagrams (DFDs)

#### Level 0: Context Diagram
The Level 0 Context Diagram abstracts the entire Food2Go platform, highlighting our primary external entities: Customers, Restaurants, Delivery Drivers, and the Payment Gateway.

```mermaid
graph TD
    classDef process fill:#f9f,stroke:#333,stroke-width:2px;
    classDef entity fill:#bbf,stroke:#333,stroke-width:2px;

    Customer[Customer]:::entity
    Restaurant[Restaurant Partner]:::entity
    Driver[Delivery Driver]:::entity
    PaymentGateway[Payment Gateway API]:::entity

    Food2Go((Food2Go System)):::process

    Customer -- "Order Details, Search Query" --> Food2Go
    Food2Go -- "Menu Data, Order Status" --> Customer

    Food2Go -- "Order Request" --> Restaurant
    Restaurant -- "Order Acceptance, Prep Status" --> Food2Go

    Food2Go -- "Delivery Request" --> Driver
    Driver -- "GPS Location, Delivery Status" --> Food2Go

    Food2Go -- "Payment Auth Request" --> PaymentGateway
    PaymentGateway -- "Auth Confirmation/Denial" --> Food2Go
```

#### Level 1: Core Process Decomposition
The Level 1 DFD decomposes the system into isolated sub-systems: Menu Management, Order Processing, Delivery Tracking, Feedback, and Account Maintenance.

```mermaid
flowchart TD
    classDef process fill:#f9f,stroke:#333,stroke-width:2px;
    classDef entity fill:#bbf,stroke:#333,stroke-width:2px;
    classDef datastore fill:#ffd,stroke:#333,stroke-width:2px;

    %% External Entities
    Customer[Customer]:::entity
    Restaurant[Restaurant]:::entity
    Driver[Driver]:::entity
    PayGateway[Payment Gateway]:::entity

    %% Processes
    P1((1.0 Manage Menus <br> & Search )):::process
    P2((2.0 Process <br> Orders )):::process
    P3((3.0 Track <br> Deliveries )):::process
    P4((4.0 Process <br> Feedback )):::process
    P5((5.0 Manage <br> Accounts )):::process

    %% Data Stores
    D1[(D1: User DB)]:::datastore
    D2[(D2: Restaurant/Menu DB)]:::datastore
    D3[(D3: Order DB)]:::datastore
    D4[(D4: Reviews DB)]:::datastore

    %% Flows P5
    Customer -- "Updates Credentials" --> P5
    P5 -- "Secures Data" --> D1

    %% Flows P1
    Restaurant -- "Updates Menus" --> P1
    P1 -- "Reads/Writes" --> D2
    Customer -- "Search Query" --> P1
    P1 -- "Returns Menus" --> Customer
    
    %% Flows P2
    Customer -- "Submits Order" --> P2
    P2 -- "Validates User" --> D1
    P2 -- "Fetch Price" --> D2
    P2 -- "Auth Request" --> PayGateway
    PayGateway -- "Receipt" --> P2
    P2 -- "Saves New Order" --> D3
    P2 -- "Dispatch Request" --> Restaurant
    
    %% Flows P3
    D3 -- "Fetch Active Orders" --> P3
    Restaurant -- "Food Ready" --> P3
    P3 -- "Assigns Delivery" --> Driver
    Driver -- "GPS Pings" --> P3
    P3 -- "Updates ETA" --> Customer
    P3 -- "Updates Status" --> D3

    %% Flows P4
    Customer -- "Review Rating" --> P4
    P4 -- "Verifies Completion" --> D3
    P4 -- "Stores Rating" --> D4
    D4 -- "Aggregates Score" --> P1
```

## Environment Setup

Follow these steps to configure your local development environment and run the application via the command-line interface (CLI).

### Prerequisites
*   **JDK**: Java Development Kit 17.
*   **Android SDK**: Ensure SDK Platform for API Level 34 (Android 14) is downloaded and configured.
*   **ADB Environment**: Ensure you have an active emulator or a physical device connected with developer options enabled.

### Build and Run Instructions (CLI)

1.  **Clone the Repository**:
    ```bash
    git clone <repository_url>
    cd Food2Go
    ```

2.  **Make the Gradle Wrapper Executable** *(Unix/macOS only)*:
    ```bash
    chmod +x gradlew
    ```

3.  **Clean and Build the Project**:
    This will download all necessary Gradle dependencies and compile the debug APK.
    ```bash
    ./gradlew clean build
    ```

4.  **Install on Connected Device / Emulator**:
    This command compiles the project and automatically installs the resulting APK onto your default connected Android device or emulator.
    ```bash
    ./gradlew installDebug
    ```

## Technical Stack

*   **Language**: Kotlin
*   **Build System**: Gradle (Kotlin DSL `build.gradle.kts`)
*   **UI Paradigm**: Android XML / View or Jetpack Compose (Based on module specifics)

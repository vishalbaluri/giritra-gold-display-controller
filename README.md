# Giritra Gold Display Controller

Android application developed in Java for controlling and managing Giritra Gold Rate Display systems through an ESP32-based controller over Wi-Fi.

---

## Overview

Giritra Gold Display Controller is designed for jewellery showrooms, gold merchants, bullion traders, and precious metal businesses to manage digital gold rate display boards in real time.

The application allows operators to update gold and silver rates instantly while automatically displaying the current date and time on the connected LED display board.

The system communicates with an ESP32-based controller over Wi-Fi to ensure fast and reliable display updates.

---

## Features

### Gold & Silver Rate Management

* Real-time gold rate updates
* Real-time silver rate updates
* Multiple rate field management
* Instant display synchronization

### Automatic Time & Date Display

* Automatic clock display
* Automatic date display
* Continuous time synchronization
* Real-time display refresh

### Display Management

* Dynamic content updates
* Live display control
* Instant content modification
* Display refresh support

### Device Connectivity

* ESP32 connection monitoring
* Wi-Fi connectivity verification
* Network status management

### Real-Time Communication

* HTTP communication with ESP32
* Fast data transmission
* Reliable display synchronization

### Local Data Persistence

* SharedPreferences integration
* Automatic restoration of saved rates
* Persistent configuration storage

### User Authentication

* Secure login functionality
* Controlled access to display management

---

## Technology Stack

### Frontend

* Android XML Layouts
* Material Design Components

### Backend Logic

* Java

### Networking

* OkHttp / HTTP Communication

### Local Storage

* SharedPreferences

### Device Communication

* ESP32 Wi-Fi Controller

---

## Project Structure

```text
app/
├── src/main/java
│   ├── LoginActivity.java
│   ├── MainActivity.java
│   ├── SettingsActivity.java
│   └── Utility Classes
│
├── src/main/res
│   ├── layout
│   ├── drawable
│   ├── values
│   └── mipmap
│
├── AndroidManifest.xml
└── build.gradle.kts
```

---

## Requirements

* Android Studio
* Android SDK 24+
* Java 8+
* ESP32 Device
* Wi-Fi Network

---

## Installation

### Clone Repository

```bash
git clone <repository-url>
```

### Open Project

1. Open Android Studio
2. Select Open Existing Project
3. Choose the project folder

### Build Project

```bash
./gradlew build
```

### Run Application

1. Connect an Android device or emulator
2. Click Run in Android Studio

---

## Usage

### Step 1

Launch the application.

### Step 2

Login using authorized credentials.

### Step 3

Connect to the ESP32 Wi-Fi network.

### Step 4

Verify device connectivity status.

### Step 5

Enter gold and silver rates.

### Step 6

Send updated data to the display controller.

### Step 7

Verify updated rates on the display board.

### Step 8

Monitor automatic date and time updates on the display.

---

## Permissions Used

* INTERNET
* ACCESS_NETWORK_STATE
* ACCESS_WIFI_STATE

---

## Key Functionalities

* Gold rate display management
* Silver rate display management
* Automatic date display
* Automatic time display
* Real-time display updates
* ESP32 communication
* Wi-Fi connectivity monitoring
* Local data persistence

---

## Use Cases

* Jewellery Showrooms
* Gold Retail Stores
* Bullion Trading Centers
* Precious Metal Dealers
* Financial Information Displays
* Digital Gold Rate Boards

---

## Future Enhancements

* Cloud-based rate synchronization
* Multiple display support
* Remote display management
* Historical rate tracking
* Automated market data integration
* Analytics dashboard

---

## Security Notes

* Store credentials securely.
* Avoid exposing production endpoints publicly.
* Use secure communication methods in production deployments.

---

## Author

Developed for Giritra Gold Rate Display Management System.

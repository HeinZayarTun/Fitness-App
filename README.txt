## 🚀 Installation & Setup Guide

---

### ✅ Prerequisites

Before you begin, ensure the following software is installed on your system:

1. **Android Studio**
   Download and install the latest version from the official site:
   👉 [https://developer.android.com/studio](https://developer.android.com/studio)

2. **Visual Studio Code**
   Get the code editor here:
   👉 [https://code.visualstudio.com/download](https://code.visualstudio.com/download)

3. **XAMPP Control Panel (v3.3.0)**
   Install XAMPP to set up a local server environment:
   👉 [https://www.apachefriends.org/download.html](https://www.apachefriends.org/download.html)

4. **MySQL**
   MySQL is included with the XAMPP package and will be used as the backend database.

---

## 📱 Getting Started with the Fitness Tracking App

---

### 1️ Import the Database

* Launch **phpMyAdmin** via [http://localhost/phpmyadmin](http://localhost/phpmyadmin).
* Create a new database named: `mobileapphzt`.
* Navigate to the **Import** tab.
* Click **Browse** and select the provided `.sql` file containing schema & seed data.
* Press **Go** to execute the import.

---

### 2️ Open the Backend Project in VS Code

* Start **Visual Studio Code**.
* Select `File > Open Folder` and browse to the backend directory of the project. (which is "BackendServer_For_HZT_Mobile" folder in my assignment folder)

---

### 3️ Configure Database Credentials

* Open the `dbconfig.php` file inside the backend project.
* Ensure the following variables are correctly set to match your environment:

```php
$host = 'localhost';
$db   = 'mobileapphzt';
$user = 'root';  // Update if using a different user
$pass = '';  // Enter your MySQL password if set
$charset = 'utf8mb4';
```

* Save your changes.

---

### 4️ Set the Backend Base URL in Android Studio

* Navigate to `RetrofitInstance.kt` located inside the package `com.example.fitnessapp`.
* Replace the placeholder with your local server’s IP address and directory:

```kotlin
private const val BASE_URL = "http://<your-ip-address>/BackendServer_For_HZT_Mobile/"
```

* For example:
  `"http://192.168.1.12/BackendServer_For_HZT_Mobile/"`

*Tip:
Type and enter "ipconfig" in your command prompt if you don't know your ip address.

---

### 5️ Add Your Google Maps API Key

* Open `strings.xml` in `app/src/main/res/values/`.
* Insert your Google API key:

```xml
<string name="google_map_api_key">YOUR_API_KEY_HERE</string>
```

* Replace `YOUR_API_KEY_HERE` with the key obtained from [Google Cloud Console](https://console.cloud.google.com/).

---

### 6️ Running the App on Android Devices

#### 📱 On an Emulator:

* Open **Android Studio**.
* Go to `Tools > Device Manager`.
* Create a new virtual device (e.g., Pixel 5 with Android API 30 or higher).
* Launch the emulator.
* Click **Run** to build and deploy the app.

#### 📲 On a Physical Device:

* Enable **Developer Options** and **USB Debugging** on your Android device.
* Connect it via USB and allow the connection.
* Choose your device in Android Studio and click **Run**.

> ⚠️ Ensure your PC and Android device are connected to the **same Wi-Fi network** when using a physical device.

---

## 🔐 Testing Credentials

Use the following demo account to explore the app:

* **Email**: `xann@gmail.com`
* **Password**: `Password1234`

---

### 🔄 Final Reminder

Ensure that your `dbconfig.php` file contains the correct credentials for your local MySQL instance. Misconfigured settings will prevent the backend from connecting properly.

---

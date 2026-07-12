# 🌍 WEB TRANSLATOR  
A Java-based multilingual translator with **offline speech recognition (Vosk)**, **translation**, and **database-backed history logging**.  
Built with **Java Swing**, **Vosk**, **MySQL**, and **HTTP APIs**.

---

## 🚀 Features

### 🎤 **Offline Speech Recognition**
- Uses **Vosk** models (supports 20+ languages)
- Fully offline STT → works without internet  
- Custom popup mic UI with:
  - Live listening indicator  
  - Status messages  
  - Automatic model switching  

### 🌐 **Online Text Translation**
- Translates between **any two languages** supported in your dropdown  
- Auto-detects characters, normalizes text  
- Uses HTTP GET request to a translation API  
- Built-in retry system & error handling  

### 🔄 **Smart UI Controls**
- Swap languages button  
- Clear text  
- Translate button  
- Modern rounded “pill” buttons  
- Large text areas for input/output  
- Slick dropdown styling  

### 💾 **Database Logging (MySQL)**
Every translation is stored with:
- Source text  
- Translated text  
- From/To languages  
- Timestamp  

Stored in MySQL table:  
```
translator.history
```

### 📊 **History Table Management**
- Auto-creates table if not found  
- Fetches history  
- Clean API to retrieve & display  
- Uses PreparedStatements for safety  

---

## 📂 Project Structure

```
WEB-TRANSLATOR/
│
├── src/
│   ├── TsAppTest78.java        # Main UI + Speech + Translation
│   └── TesterData.java         # DB handling
│
├── lib/                        # JAR dependencies (vosk, json, mysql, etc.)
│
├── .vscode/                    # VSCode Java settings
├── README.md
├── .gitignore
└── .classpath
```

---

## 🛠 Dependencies

### Required
- **Java 8+**
- **MySQL Server**
- **Vosk Models** (offline STT)
- **JSON library**
- **Vosk Java bindings** (DLL + JAR)
- **MySQL Java Connector (mysql-connector-j)**

Place your downloaded Vosk models in:

```
D:\voice input modules\
```

Sample models you have:
```
vosk-model-small-en-us-0.15  
vosk-model-small-hi-0.22  
vosk-model-fr-0.22  
vosk-model-ja-0.22  
...
```

---

## ⚙️ Setup Instructions

### 1️⃣ Clone the repository
```
git clone https://github.com/vansh-gg/WEB-TRANSLATOR.git
cd WEB-TRANSLATOR
```

### 2️⃣ Add required JARs to `lib/`
- vosk.jar  
- json.jar  
- mysql-connector-j-x.x.x.jar  
- Any UI helpers you used  

### 3️⃣ Install MySQL & Create database
Run:

```sql
CREATE DATABASE translator;
USE translator;

CREATE TABLE history (
  id INT AUTO_INCREMENT PRIMARY KEY,
  input_text TEXT,
  output_text TEXT,
  from_lang VARCHAR(20),
  to_lang VARCHAR(20),
  created TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

Your code auto-creates if missing, but keep this for reference.

### 4️⃣ Configure MySQL credentials  
In **TesterData.java**:
```java
private static final String USER = "root";
private static final String PASSWORD = "ditter";
```

(Change as needed)

### 5️⃣ Run the application
```
javac -cp "lib/*;src" src/TsAppTest78.java
java -cp "lib/*;src" TsAppTest78
```

---

## 🎙 Supported Voice Languages (Based on Your Models)

Your project supports any Vosk model you place in:

```
D:\voice input modules\
```

From your screenshot, supported STT languages include:

- English (US, IN, GB)
- Hindi
- Arabic
- Chinese
- Japanese
- Korean
- Spanish
- French
- German
- Russian
- Turkish
- Portuguese
- Ukrainian
- Polish  
(and many more…)

---

## ✨ UI Screenshots (Add Later)

```
📌 UI Screenshot 1 – Main translator window
📌 UI Screenshot 2 – Speak popup
📌 UI Screenshot 3 – History table (future)
```

---

## 🔧 Code Architecture Overview

### **TsAppTest78.java**
- Builds the Swing UI  
- Handles:
  - Translate button → `translateAndSave()`
  - Speak button → `openSpeakPopup()`
  - Model loading via `Model(voskPath)`  
  - Vosk Recognizer microphone streaming  
  - API translation (HTTP GET)  
  - Styling methods (`pillButton`, `primaryButton`, etc.)

### **TesterData.java**
- MySQL connection  
- Ensures `history` table exists  
- Saves translation rows  
- Fetches history records  

---

## 🚀 Future Enhancements
- Add history UI panel  
- Add export CSV for translations  
- Switch to offline translation APIs (Argos Translate)  
- Add TTS output  
- Add Dark Mode  
- Package as `.exe` using Launch4j  

---

## 📜 License
MIT License (recommended)  
Or choose any license you prefer.

---

## 👨‍💻 Author
**Vansh
Yash
Naavya
Shlok**  
Java Developer + Speech/Translation experiments  

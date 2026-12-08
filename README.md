# 📊 Population Analytics Pro

A modern, dark-themed Java Swing desktop application built in **Visual Studio Code** for visualizing and comparing global demographic trends across **30 countries (1995–2025)**.

## ✨ Key Features
* **Single Country Visualization:** Interactive population pyramid broken down into 5 age groups (`0-18`, `19-35`, `36-55`, `56-75`, `76+`) across Male, Female, and Others/Non-binary demographics.
* **Side-by-Side Comparison Mode:** Compare demographic distributions between two different countries or across different years simultaneously.
* **Statistical Summary:** Automatic calculation of total population counts and percentage breakdowns per gender.
* **PNG Export:** One-click export of the rendered analytical graph as a high-resolution `population_analysis.png` image.
* **Custom Dark UI:** Built with custom rounded buttons (`RoundButton`), gradient headers, and anti-aliased 2D graphics (`GraphPanel`).

## 🛠️ Tech Stack
* **Language:** Java 17
* **GUI Framework:** Java Swing & AWT (Graphics2D)
* **Build Tool:** Apache Maven (`pom.xml`)
* **IDE:** Visual Studio Code

## 📸 Screenshots
## 📸 Screenshots

### 1. Welcome Screen
![Home Screen](screenshots/home_screen.png)

### 2. Single Country Analytics
![Single Country View](screenshots/single_view.png)

### 3. Side-by-Side Comparison
![Comparison View](screenshots/compare_view.png)



## 🚀 How to Run in VS Code

1. **Prerequisites:**
   * Install **Java JDK 17** (or higher).
   * Install the **Extension Pack for Java** in VS Code.
2. **Clone & Open:**
   ```bash
   git clone https://github.com/<your-username>/PopulationApp.git
   ```
   Open the `PopulationApp` folder in **VS Code**.
3. **Run the App:**
   * Press `F5` (or open `src/populationapp/PopulationApp.java` and click **Run**).

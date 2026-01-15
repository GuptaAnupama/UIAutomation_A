# Playwright Automation Framework (Java)

This repository contains a **modular Playwright automation framework using Java**, designed to support **UI and API automation** with a **shared core module**.  
The framework follows **enterprise best practices**, is **CI/CD ready**, and is easy to scale for multiple teams.

---

## 📂 Project Structure

.
├── api-automation/ # API automation tests
├── ui-automation/ # UI automation tests
├── automation-core/ # Shared utilities and base framework
├── src/ # Root-level resources (if applicable)
├── .settings/ # IDE-specific settings
├── pom.xml # Parent Maven POM
├── .project # Eclipse project configuration
├── .classpath # Eclipse classpath configuration


---

## 🧩 Module Details

### 🔹 automation-core
Common framework module used by both UI and API automation.

Includes:
- Playwright initialization & lifecycle
- Base test classes
- API client utilities
- Configuration management
- Common helpers and utilities

---

### 🔹 api-automation
Contains:
- API automation tests using **Playwright APIRequestContext**
- REST API validations
- Authentication handling (JWT / OAuth)
- Positive, negative, and security test cases

---

### 🔹 ui-automation
Contains:
- UI automation tests using **Playwright UI**
- Page Object Model (POM)
- Cross-browser execution
- End-to-end user flows
- UI + API combined scenarios (if needed)

---

## 🛠️ Technology Stack

- **Language:** Java  
- **Automation Tool:** Playwright (Java)  
- **Build Tool:** Maven  
- **Test Framework:** JUnit 5  
- **Reporting:** Allure / Extent Reports (optional)  
- **IDE Support:** Eclipse, IntelliJ IDEA  

---

## ✅ Prerequisites

- Java 17 or higher  
- Maven 3.8+  
- Node.js (required for Playwright browsers)  

---

## 📥 Install Playwright Browsers

Run once after cloning the repo:

```bash
mvn exec:java -e \
 -Dexec.mainClass=com.microsoft.playwright.CLI \
 -Dexec.args="install"

▶️ Running Tests
Run All Tests
mvn clean test

Run Only API Automation
mvn -pl api-automation test

Run Only UI Automation
mvn -pl ui-automation test

🔐 Environment Configuration

Set required environment variables before running tests.

Linux / macOS
export BASE_URL=https://your-app-url.com
export API_TOKEN=your_jwt_token

Windows (PowerShell)
setx BASE_URL "https://your-app-url.com"
setx API_TOKEN "your_jwt_token"

📊 Reporting (Optional)
Allure Report
mvn clean test
allure serve target/allure-results


The HTML report will open automatically in the browser.
# ⚡ IronPulse™ Gym Membership Registration & Management System
> **A Modern, Interactive Desktop Application Built with Java 21 & JavaFX 21**

Designed specifically for college project exhibitions, lab assessments, and faculty demonstrations. Features a high-contrast **Dark Navy & Neon Green** cyberpunk athletic theme, responsive dashboard metrics, real-time fee calculation, persistent CSV storage, and member management.

---

## 📸 Key Features

### 1. 🎨 Modern Dark Navy & Neon Green UI
- **Color Palette**: Dark Navy background (`#0A0E1A`), Elevated cards (`#161F36`), Glowing Neon Green accents (`#00FF87`), and Crisp Typography.
- **Micro-Interactions**: Smooth hover translations (`setOnMouseEntered` / `setOnMouseExited`), glowing drop shadows, rounded corners, and custom-styled scrollbars.
- **Responsive Layout**: Sidebar navigation + top breadcrumb bar with digital clock ticker + flexible center view using JavaFX `BorderPane` and `ScrollPane`.

### 2. 📝 Member Registration & Live Pass Generator
- **Auto-generated Member ID** (e.g., `GYM-1001`, `GYM-1002`, ...).
- **Candidate Fields**: Full Name, Age (12–100), Gender, 10-Digit Phone, and Validated Email.
- **Membership Plans**:
  - **Basic**: ₹500/month (Locker room, gym floor, hydration)
  - **Standard**: ₹1,000/month (+ Group classes, cardio, sauna)
  - **Premium**: ₹1,500/month (+ VIP lounge, 24/7 access, diet plan)
- **Durations & Volume Discounts**:
  - `1 Month`: 0% discount
  - `3 Months`: 5% discount
  - `6 Months`: 10% discount
  - `12 Months`: 20% discount *(Best Value)*
- **Start Date & Auto Expiry Calculation**: Expiry date updates dynamically based on the chosen duration.
- **Optional Personal Training Add-on**: Flat ₹500/month.
- **Live Fee Calculator**: Beside the form, dues update dynamically with every input.
- **Printable Pass / Receipt**: Formatted registration summary alert with breakdown.

### 3. 👥 Member Management & Directory
- **JavaFX `TableView`**: Displays Member ID, Full Name, Plan Tier, Duration, Phone, Expiry Date, Status Badge, and Total Fee.
- **Interactive Search**: Real-time filtering across Name, Member ID, Phone, and Email.
- **Multi-Filter Dropdowns**: Filter by Status (`Active Only` vs `Expired Only`) and Plan (`Basic`, `Standard`, `Premium`).
- **Profile Inspector Card**: Selecting any row displays a full demographical and financial profile in the right inspection drawer.
- **Edit Member Modal**: Live recalculation of dues if plan/duration/add-ons are altered.
- **Delete Member**: Confirmation alert dialog before permanent deletion.

### 4. 📊 Operations Dashboard
- **Metric Cards**:
  - Total Registered Members
  - Active Passes (Live)
  - Expired Passes (Pending renewal)
  - Total Gross Revenue Collected (₹)
- **Plan Breakdown**: Distribution badges for Basic, Standard, Premium, and Personal Training ratios.
- **Recent Registrations Table**: Quick view of latest 6 registered members.

### 5. 🧮 Interactive Fee & Quote Calculator
- Simulator tool for gym sales staff and walk-in prospects.
- Side-by-side Duration Comparison Matrix comparing 1, 3, 6, and 12-month savings.
- "Enroll Member With This Quote" button directly pre-fills the registration form.

### 6. 💾 Persistence
- Pure CSV storage (`data/members.csv`) — no heavy database server or external SQL configuration needed.
- Data persists across restarts. Initial sample dataset is pre-seeded automatically.

---

## 📁 Project Folder Structure

```
c:\gym_management\
│
├── .classpath                         # Eclipse IDE classpath configuration
├── .project                           # Eclipse IDE project configuration
├── .settings\
│   └── org.eclipse.jdt.core.prefs     # Eclipse compiler compliance (Java 21)
├── pom.xml                            # Optional Maven build descriptor
├── run.bat                            # Double-click script to run on Windows
├── build.bat                          # Double-click script to compile on Windows
├── test.bat                           # Double-click script to run test suite
├── README.md                          # Full documentation
│
├── data\
│   └── members.csv                    # CSV persistence storage
│
├── lib\                               # JavaFX 21.0.2 Windows SDK JARs
│   ├── javafx.base.jar
│   ├── javafx.controls.jar
│   ├── javafx.fxml.jar
│   ├── javafx.graphics.jar
│   ├── javafx.media.jar
│   ├── javafx.swing.jar
│   └── javafx.web.jar
│
├── bin\                               # Compiled .class files and resources
│
└── src\
    ├── com\gym\
    │   ├── Launcher.java              # JavaFX entry point (bypasses module check)
    │   │
    │   ├── model\
    │   │   ├── Member.java            # Member entity model
    │   │   └── MembershipPlan.java    # Enum with plans & base pricing
    │   │
    │   ├── service\
    │   │   ├── FeeCalculator.java     # Fee calculation & discount engine
    │   │   └── MemberStorageService.java # CSV persistence and CRUD
    │   │
    │   ├── ui\
    │   │   ├── AlertUtil.java         # Dark-themed styled dialogs
    │   │   ├── DashboardView.java     # Metrics & KPI overview
    │   │   ├── FeeCalculatorView.java # Interactive pricing simulator
    │   │   ├── MainApp.java           # JavaFX Application & Sidebar layout
    │   │   ├── MemberManagementView.java # TableView, Search, Edit, Delete
    │   │   └── MemberRegistrationView.java # Registration form with live fee box
    │   │
    │   └── test\
    │       └── GymSystemTest.java     # Automated verification suite (10 tests)
    │
    └── resources\
        └── styles.css                 # Dark navy & neon green CSS stylesheet
```

---

## 🚀 How to Run in Eclipse IDE

### Option A: Open as an Eclipse Java Project (Recommended & Simplest)

1. Open **Eclipse IDE 2023-12 (or later)** with **Java 21** installed.
2. Click **File** ➔ **Open Projects from File System...**
3. In **Import Source**, click **Directory...** and select `C:\gym_management`.
4. Click **Finish**. Eclipse will recognize the `.project` and `.classpath` automatically.
5. In the **Package Explorer**, expand `src` ➔ `com.gym`.
6. Right-click [`Launcher.java`](file:///c:/gym_management/src/com/gym/Launcher.java) ➔ **Run As** ➔ **Java Application**.

> **Note on VM Arguments in Eclipse:**
> If you run [`MainApp.java`](file:///c:/gym_management/src/com/gym/ui/MainApp.java) directly and your Eclipse JRE requires explicit JavaFX module declarations:
> 1. Right-click [`MainApp.java`](file:///c:/gym_management/src/com/gym/ui/MainApp.java) ➔ **Run As** ➔ **Run Configurations...**
> 2. Go to the **Arguments** tab.
> 3. Under **VM arguments**, paste:
>    ```
>    --module-path "${workspace_loc:gym_management}/lib" --add-modules javafx.controls,javafx.fxml
>    ```
> 4. Click **Apply** and **Run**.

---

### Option B: Import as Existing Maven Project

1. In Eclipse, click **File** ➔ **Import...**
2. Choose **Maven** ➔ **Existing Maven Projects** ➔ click **Next**.
3. Set **Root Directory** to `C:\gym_management` and click **Finish**.
4. In Eclipse, right-click the project ➔ **Run As** ➔ **Maven Build...** ➔ Goals: `javafx:run` ➔ **Run**.

---

## 💻 How to Run from Command Line (Windows)

### 1. One-Click Launch:
Double-click `run.bat` in the root folder. It will compile if needed and launch the UI immediately.

### 2. Manual Command Line Steps:
```powershell
cd C:\gym_management

# 1. Compile
& "C:\Program Files\Java\jdk-21.0.12\bin\javac.exe" -encoding UTF-8 -d bin --module-path "lib" --add-modules javafx.controls,javafx.fxml (Get-ChildItem -Path src -Filter *.java -Recurse).FullName

# 2. Copy CSS to bin
Copy-Item "src\resources" "bin\" -Recurse -Force

# 3. Run Application
& "C:\Program Files\Java\jdk-21.0.12\bin\java.exe" --module-path "lib" --add-modules javafx.controls,javafx.fxml -cp "bin" com.gym.Launcher
```

---

## 🧪 Automated Test Verification

Run `test.bat` or execute:
```powershell
& "C:\Program Files\Java\jdk-21.0.12\bin\java.exe" --module-path "lib" --add-modules javafx.controls,javafx.fxml -cp "bin" com.gym.test.GymSystemTest
```

**Results:**
```
==========================================
  RUNNING IRONPULSE SYSTEM TEST SUITE     
==========================================
✔ Test 1 Passed: Basic 1 Mo = ₹500 (0% discount)
✔ Test 2 Passed: Standard 3 Mo = ₹2,850 (5% discount)
✔ Test 3 Passed: Premium 6 Mo + PT = ₹10,800 (10% discount)
✔ Test 4 Passed: Premium 12 Mo + PT = ₹19,200 (20% discount)
✔ Test 5 Passed: Initial sample members loaded (count: 8)
✔ Test 6 Passed: Auto ID generated successfully: GYM-1009
✔ Test 7 Passed: Member added and retrieved successfully
✔ Test 8 Passed: Member search found query match
✔ Test 9 Passed: Member updated successfully
✔ Test 10 Passed: Member deleted successfully
==========================================
RESULT: 10 / 10 TESTS PASSED!
==========================================
```

---

## 👨‍🏫 Live Demonstration Tips for Faculty & Judges
1. **Dashboard First**: Show the 4 metric cards (Total, Active, Expired, Revenue) and explain how they dynamically derive from `data/members.csv`.
2. **Interactive Registration**:
   - Demonstrate the auto-generated ID (`GYM-1009`).
   - Change plans from Basic to Standard to Premium and observe the live pricing receipt updating immediately.
   - Switch duration to 12 Months to show the 20% discount calculation.
   - Toggle Personal Training to show `+₹500/month`.
   - Submit invalid data (e.g., age 5 or invalid email) to showcase friendly validation alerts.
   - Complete valid registration and show the formatted official pass summary.
3. **Directory & Management**:
   - Filter by `Expired Only` to show how past members are identified for renewal.
   - Type in the search box to demonstrate real-time filtering.
   - Click a member row to demonstrate the profile inspection drawer on the right.
   - Edit a member to demonstrate real-time fee recalculation on update.
   - Delete a member and show the confirmation prompt.
4. **Fee Calculator**:
   - Open the Fee Calculator tab to demonstrate the savings matrix across 1, 3, 6, and 12-month packages.
   - Click "Enroll Member With This Quote" to demonstrate seamless view-to-view pre-filling!

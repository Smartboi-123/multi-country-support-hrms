# How to Compile & Run

## Directory layout

```
MultiCountryHRMS/
├── build.ps1                          <- automated build script
├── src/
│   └── com/hrms/                      <- your MultiCountry code
└── (Benefits_Administration cloned separately)
```

---

## Option A — Standalone (no Benefits subsystem needed)

Works immediately. Uses in-memory data only.

```powershell
cd C:\Users\viraj\Documents\MultiCountryHRMS\src

# Compile (exclude integration + IntegratedMain)
& "C:\Program Files\Java\jdk-25\bin\javac.exe" -d . `
  com/hrms/db/repositories/multicountry/*.java `
  com/hrms/repository/*.java `
  com/hrms/designpatterns/factory/*.java `
  com/hrms/designpatterns/adapter/*.java `
  com/hrms/designpatterns/observer/*.java `
  com/hrms/service/MultiCountryService.java `
  com/hrms/ui/HRMSMainFrame.java `
  com/hrms/Main.java

# Run
& "C:\Program Files\Java\jdk-25\bin\java.exe" -cp . com.hrms.Main
```

---

## Option B — Fully Integrated (Benefits_Administration + JAR)

### Step 1 — Clone Benefits_Administration
```
git clone https://github.com/PooravBolar/Benefits_Administration.git
```

### Step 2 — Note the path to its source
```
C:\path\to\Benefits_Administration\OOAD_proj\src\main\java
```

### Step 3 — Compile everything together
```powershell
cd C:\Users\viraj\Documents\MultiCountryHRMS\src

$JAR = "C:\Users\viraj\Downloads\hrms-database-1.0-SNAPSHOT.jar"
$BEN = "C:\path\to\Benefits_Administration\OOAD_proj\src\main\java"

# Collect all source files
$mc  = (Get-ChildItem com/hrms -Recurse -Filter *.java).FullName
$ben = (Get-ChildItem $BEN -Recurse -Filter *.java).FullName

# Compile
& "C:\Program Files\Java\jdk-25\bin\javac.exe" `
  -cp ".;$JAR" `
  -d . `
  ($mc + $ben)

# Run integrated
& "C:\Program Files\Java\jdk-25\bin\java.exe" `
  -cp ".;$JAR" `
  com.hrms.IntegratedMain
```

### Or use the build script:
```powershell
cd C:\Users\viraj\Documents\MultiCountryHRMS
# Edit BENEFITS_SRC path in build.ps1 first, then:
.\build.ps1 -integrated
```

---

## What each entry point does

| Class | What it runs |
|---|---|
| `com.hrms.Main` | Standalone — in-memory data, 8 tabs, no external dependencies |
| `com.hrms.IntegratedMain` | Integrated — wires Benefits_Administration facades + JAR DAOs |

---

## Integration architecture

```
HRMSMainFrame (Swing UI — 9 tabs)
       │
MultiCountryService
       ├── MultiCountryRepositoryImpl  (in-memory / JAR-backed)
       ├── DTOFactory                  [Factory Pattern]
       ├── PayrollAdapter              [Adapter Pattern]  ──► ExternalPayrollSystem
       ├── ComplianceManager           [Observer Pattern]
       │       ├── HRSystem
       │       ├── FinanceSystem
       │       └── BenefitsEventBridge ──────────────────► BenefitsEventPublisher
       │                                                         ├── AuditEventListener
       │                                                         └── NotificationEventListener
       └── BenefitsSubsystemBridge
               ├── BenefitsCatalogFacade  ──► BenefitPlanDAO
               ├── EnrollmentFacade       ──► EnrollmentServiceImpl
               │                                   └── EligibilityServiceImpl [Strategy]
               └── BenefitsProfileFacade  ──► EmployeeBenefitsProfileManager [Singleton]
```

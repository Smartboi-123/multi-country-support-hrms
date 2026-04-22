package com.hrms.designpatterns.mobility;

import java.util.HashMap;
import java.util.Map;

// ══════════════════════════════════════════════════════════════════════
//  EMPLOYEE TRANSFER — 3 REAL-WORLD EDGE CASES
//
//  Case 1 (Proxy Pattern)    — Employee not in US database
//  Case 2 (Memento Pattern)  — Role levels differ between countries
//  Case 3 (Translator)       — Role names differ between countries
// ══════════════════════════════════════════════════════════════════════


// ── Shared: A simple employee record ──────────────────────────────────

class EmployeeRecord
{
    String employeeID, name, countryCode, role, currency, benefitPlanID;
    double baseSalary;

    EmployeeRecord(String id, String name, String country, String role,
                   double salary, String currency, String benefitPlanID)
    {
        this.employeeID   = id;
        this.name         = name;
        this.countryCode  = country;
        this.role         = role;
        this.baseSalary   = salary;
        this.currency     = currency;
        this.benefitPlanID = benefitPlanID;
    }

    public String toString()
    {
        return employeeID + " | " + name + " | " + role
            + " | " + currency + " " + baseSalary
            + " | Benefits: " + benefitPlanID + " | Country: " + countryCode;
    }
}


// ── Case 1: Proxy Pattern ─────────────────────────────────────────────
//
//  Problem : EMP001 was hired in India. He's transferred to the US
//            subsidiary, but the US database has NO record of him.
//  Solution: TransferProxy checks US first, falls back to India DB,
//            then converts salary INR→USD and assigns a US benefit plan.
//            No new DB entry is created — it's a runtime-only adaptation.

class IndiaDB
{
    private Map<String, EmployeeRecord> records = new HashMap<>();

    IndiaDB()
    {
        records.put("EMP001", new EmployeeRecord(
            "EMP001", "Arjun Sharma", "IN", "Senior SD",
            1800000, "INR", "IN-HEALTH-GOLD"
        ));
    }

    EmployeeRecord find(String id) { return records.get(id); }
}

class USDB
{
    private Map<String, EmployeeRecord> records = new HashMap<>();

    USDB()
    {
        // EMP001 is NOT here — this is the edge case
        records.put("EMP099", new EmployeeRecord(
            "EMP099", "John Carter", "US", "SD",
            120000, "USD", "US-HEALTH-401K"
        ));
    }

    EmployeeRecord find(String id) { return records.get(id); }
}

class TransferProxy
{
    private USDB    usDB;
    private IndiaDB indiaDB;

    // 1 INR = 0.012 USD (approximate)
    private static final double INR_TO_USD = 0.012;

    TransferProxy(USDB usDB, IndiaDB indiaDB)
    {
        this.usDB    = usDB;
        this.indiaDB = indiaDB;
    }

    EmployeeRecord findEmployee(String id)
    {
        // Step 1: Try US DB
        EmployeeRecord emp = usDB.find(id);
        if (emp != null)
        {
            System.out.println("[Proxy] Found " + id + " directly in US DB.");
            return emp;
        }

        // Step 2: Not found — fall back to India DB
        System.out.println("[Proxy] " + id + " not in US DB. Checking India DB...");
        emp = indiaDB.find(id);
        if (emp == null)
        {
            System.out.println("[Proxy] Employee not found anywhere.");
            return null;
        }

        // Step 3: Adapt India record for US context (no DB write — proxy only)
        double usdSalary = Math.round(emp.baseSalary * INR_TO_USD * 100.0) / 100.0;
        EmployeeRecord adapted = new EmployeeRecord(
            emp.employeeID, emp.name, "US", emp.role,
            usdSalary, "USD", "US-HEALTH-401K"
        );

        System.out.println("[Proxy] Adapted record: INR " + emp.baseSalary
            + " → USD " + usdSalary + ", assigned US benefit plan.");
        return adapted;
    }
}


// ── Case 2: Memento Pattern ───────────────────────────────────────────
//
//  Problem : India has sub-levels (Junior SD, SD, Senior SD, Principal SD).
//            US only has SD and Manager.
//            When EMP001 ("Senior SD") transfers, he becomes "SD" in the US.
//            When he RETURNS, we must restore "Senior SD" — not guess it.
//  Solution: Save a snapshot (Memento) before transfer. Restore on return.

// The snapshot — stores the employee's state before transfer
class TransferSnapshot
{
    // All fields are final — a snapshot must never be changed
    final String employeeID, role, country, currency, benefitPlanID;
    final double salary;

    TransferSnapshot(EmployeeRecord emp)
    {
        this.employeeID   = emp.employeeID;
        this.role         = emp.role;
        this.country      = emp.countryCode;
        this.salary       = emp.baseSalary;
        this.currency     = emp.currency;
        this.benefitPlanID = emp.benefitPlanID;
    }
}

// The caretaker — saves and restores snapshots
class SnapshotManager
{
    private Map<String, TransferSnapshot> store = new HashMap<>();

    void save(EmployeeRecord emp)
    {
        store.put(emp.employeeID, new TransferSnapshot(emp));
        System.out.println("[Snapshot] Saved state for " + emp.employeeID
            + " → Role: " + emp.role + ", Country: " + emp.countryCode);
    }

    TransferSnapshot restore(String employeeID)
    {
        return store.get(employeeID);
    }
}

// The role mapper — collapses India sub-levels to US roles
class RoleMapper
{
    static String toUSRole(String indiaRole)
    {
        switch (indiaRole.toLowerCase())
        {
            case "junior sd":
            case "sd":
            case "senior sd":       return "SD";       // all SD levels → SD in US
            case "principal sd":
            case "manager":
            case "senior manager":  return "Manager";  // senior IC/managers → Manager
            default:                return "SD";
        }
    }
}


// ── Case 3: Role Name Translator ──────────────────────────────────────
//
//  Problem : "Software Developer" in India = "Software Engineer" in US.
//            Same job, different title. The system must recognise this.
//  Solution: A lookup table maps role names between countries.

class RoleTranslator
{
    private static final Map<String, String> map = new HashMap<>();

    static
    {
        map.put("Software Developer|IN|US",       "Software Engineer");
        map.put("Senior SD|IN|US",                "Senior Software Engineer");
        map.put("HR Executive|IN|US",             "HR Specialist");
        map.put("Finance Analyst|IN|US",          "Financial Analyst");
        map.put("Software Engineer|US|IN",        "Software Developer");
        map.put("Senior Software Engineer|US|IN", "Senior SD");
        map.put("HR Specialist|US|IN",            "HR Executive");
    }

    static String translate(String role, String from, String to)
    {
        String key = role + "|" + from.toUpperCase() + "|" + to.toUpperCase();
        String result = map.getOrDefault(key, role); // fall back to original if no mapping
        System.out.println("[Translator] \"" + role + "\" (" + from + ") → \""
            + result + "\" (" + to + ")");
        return result;
    }
}


// ── Demo: Run all 3 cases ─────────────────────────────────────────────

public class TransferEdgeCaseDemo
{
    public static void main(String[] args)
    {
        IndiaDB indiaDB = new IndiaDB();
        USDB    usDB    = new USDB();

        // ── Case 1 ──────────────────────────────────────────────────────
        System.out.println("=== CASE 1: Employee not in US DB (Proxy) ===");
        TransferProxy proxy = new TransferProxy(usDB, indiaDB);
        EmployeeRecord emp  = proxy.findEmployee("EMP001");
        System.out.println("Result: " + emp);

        System.out.println();

        // ── Case 2 ──────────────────────────────────────────────────────
        System.out.println("=== CASE 2: Role level mismatch (Memento) ===");
        EmployeeRecord arjun = indiaDB.find("EMP001");
        System.out.println("Before transfer: " + arjun);

        SnapshotManager snapshots = new SnapshotManager();
        snapshots.save(arjun);                             // save "Senior SD" before changing anything

        String usRole = RoleMapper.toUSRole(arjun.role);
        System.out.println("[Transfer] Mapped \"" + arjun.role + "\" → \"" + usRole + "\" for US");
        arjun.role = usRole;
        System.out.println("In US: " + arjun);

        System.out.println("--- Returning to India ---");
        TransferSnapshot snapshot = snapshots.restore("EMP001");
        arjun.role         = snapshot.role;                // restore "Senior SD"
        arjun.baseSalary   = snapshot.salary;
        arjun.currency     = snapshot.currency;
        arjun.benefitPlanID = snapshot.benefitPlanID;
        arjun.countryCode  = snapshot.country;
        System.out.println("Restored: " + arjun);

        System.out.println();

        // ── Case 3 ──────────────────────────────────────────────────────
        System.out.println("=== CASE 3: Different role names by country (Translator) ===");
        RoleTranslator.translate("Software Developer",  "IN", "US");
        RoleTranslator.translate("Senior SD",           "IN", "US");
        RoleTranslator.translate("HR Executive",        "IN", "US");
        RoleTranslator.translate("Senior Software Engineer", "US", "IN");
        RoleTranslator.translate("Data Scientist",      "IN", "US"); // no mapping — kept as-is
    }
}

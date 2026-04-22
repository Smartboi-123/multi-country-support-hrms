package com.hrms.integration;

import com.hrms.db.entities.BenefitEnrollment;
import com.hrms.db.entities.BenefitPlan;
import com.hrms.db.entities.Employee;
import com.hrms.db.facade.HRMSDatabaseFacade;
import com.hrms.db.factory.RepositoryFactory;
import com.hrms.db.repositories.benefits.*;
import com.hrms.db.repositories.multicountry.BenefitPlanDTO;
import com.hrms.db.repositories.multicountry.CompensationDTO;
import com.hrms.db.repositories.multicountry.IMultiCountryRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * HRMSDatabaseBridge — wraps the shared HRMS database JAR.
 *
 * The JAR (hrms-database-1.0-SNAPSHOT.jar) is the single shared database layer
 * for ALL HRMS subsystems. Every team's module connects through this JAR.
 *
 * This bridge exposes:
 *   1. getMultiCountryRepository()  — DB-backed impl of IMultiCountryRepository
 *   2. Shared Benefits DAOs         — BenefitPlanDAO, EnrollmentDAO, EmployeeProfileDAO
 *   3. Convenience query methods    — getBenefitPlansAsDTO(), enrollEmployee(), etc.
 *
 * Pattern: FACADE — hides the JAR's RepositoryFactory complexity behind simple calls.
 */
public class HRMSDatabaseBridge implements IDBBridge {

    private final HRMSDatabaseFacade dbFacade;
    private final RepositoryFactory  repoFactory;

    // Shared DAOs (same instances used by Benefits_Administration and other teams)
    private final BenefitPlanDAO      benefitPlanDAO;
    private final EnrollmentDAO       enrollmentDAO;
    private final EmployeeProfileDAO  employeeProfileDAO;
    private final AuditLogDAO         auditLogDAO;

    public HRMSDatabaseBridge() {
        this.dbFacade    = HRMSDatabaseFacade.getInstance();
        this.dbFacade.initialize();                          // opens Hibernate SessionFactory
        this.repoFactory = RepositoryFactory.getInstance();

        // Use exact method names from RepositoryFactory (verified via javap)
        this.benefitPlanDAO     = repoFactory.getBenefitPlanRepository();
        this.enrollmentDAO      = repoFactory.getBenefitEnrollmentRepository();
        this.employeeProfileDAO = repoFactory.getBenefitsEmployeeProfileRepository();
        this.auditLogDAO        = repoFactory.getBenefitsAuditLogRepository();

        System.out.println("[HRMSDatabaseBridge] Connected to shared HRMS database.");
    }

    // ── Primary: DB-backed MultiCountry repository ───────────────────────

    /**
     * Returns the JAR's Hibernate-backed MultiCountryRepositoryImpl.
     * This is the REAL implementation — reads/writes from the shared database.
     * MultiCountryService uses this instead of the in-memory fallback.
     */
    public IMultiCountryRepository getMultiCountryRepository() {
        return repoFactory.getMultiCountryRepository();
    }

    // ── Cross-module: Benefits data access ──────────────────────────────

    /**
     * Fetches all benefit plans from the shared DB and converts them to DTOs.
     * Both our system and Benefits_Administration read from the same table.
     */
    public List<BenefitPlanDTO> getBenefitPlansAsDTO(String countryCode) {
        List<BenefitPlanDTO> result = new ArrayList<>();
        try {
            List<BenefitPlan> plans = benefitPlanDAO.findAll();
            for (BenefitPlan p : plans) {
                result.add(DBEntityAdapter.toBenefitPlanDTO(p, countryCode));
            }
        } catch (Exception e) {
            System.out.println("[HRMSDatabaseBridge] Could not fetch benefit plans: " + e.getMessage());
        }
        return result;
    }

    /**
     * Saves a new enrollment record to the shared DB.
     * Called from MultiCountryService.assignBenefitPlan() when integrated.
     * The Benefits_Administration team's EnrollmentDAO reads the same table.
     */
    public boolean saveEnrollment(String empId, int planId) {
        try {
            BenefitEnrollment e = new BenefitEnrollment();
            e.setEmpId(empId);
            e.setPlanId(planId);
            e.setEnrollmentStatus("PENDING");
            e.setEnrollmentDate(LocalDate.now());
            e.setDependentsInformation("None");
            enrollmentDAO.save(e);
            System.out.println("[HRMSDatabaseBridge] Enrollment saved: Emp=" + empId + " Plan=" + planId);
            return true;
        } catch (Exception ex) {
            System.out.println("[HRMSDatabaseBridge] Enrollment failed: " + ex.getMessage());
            return false;
        }
    }

    /**
     * Returns enrollments for an employee from the shared DB as display strings.
     */
    public List<String> getEnrollmentsForEmployee(String empId) {
        List<String> result = new ArrayList<>();
        try {
            List<BenefitEnrollment> list = enrollmentDAO.findByEmployeeId(empId);
            list.forEach(e -> result.add(DBEntityAdapter.toEnrollmentDisplay(e)));
        } catch (Exception e) {
            System.out.println("[HRMSDatabaseBridge] Could not fetch enrollments: " + e.getMessage());
        }
        return result;
    }

    /**
     * Returns ALL enrollments (admin view) from the shared DB.
     */
    public List<String> getAllEnrollments() {
        List<String> result = new ArrayList<>();
        try {
            enrollmentDAO.findAll().forEach(e -> result.add(DBEntityAdapter.toEnrollmentDisplay(e)));
        } catch (Exception e) {
            System.out.println("[HRMSDatabaseBridge] getAllEnrollments failed: " + e.getMessage());
        }
        return result;
    }

    /**
     * Checks if an employee is already enrolled in a plan in the shared DB.
     */
    public boolean isAlreadyEnrolled(String empId, int planId) {
        try {
            return enrollmentDAO.existsByEmployeeAndPlan(empId, planId);
        } catch (Exception e) {
            return false;
        }
    }

    // ── Cross-module: Employee data access ───────────────────────────────

    /** IDBBridge implementation — returns CompensationDTO (no entity exposed) */
    @Override
    public CompensationDTO getCompensationForEmployee(String empId) {
        Employee emp = getEmployee(empId);
        return emp != null ? DBEntityAdapter.toCompensationDTO(emp) : null;
    }

    /**
     * Fetches an employee from the shared DB.
     * The Employee entity has countryCode, currencyCode, basicPay, taxRegime —
     * all fields our MultiCountry module needs.
     */
    public Employee getEmployee(String empId) {
        try {
            return employeeProfileDAO.findById(empId);
        } catch (Exception e) {
            System.out.println("[HRMSDatabaseBridge] Employee not found: " + empId);
            return null;
        }
    }

    /**
     * Returns all employees — used for analytics (getGlobalWorkforceMetrics, etc.)
     */
    public List<Employee> getAllEmployees() {
        try {
            return employeeProfileDAO.findAll();
        } catch (Exception e) {
            System.out.println("[HRMSDatabaseBridge] getAllEmployees failed: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Updates compensation in the shared DB.
     * Ensures Benefits eligibility strategies (SalaryBandEligibilityStrategy)
     * see the latest salary data immediately.
     */
    public void updateEmployeeCompensation(CompensationDTO dto) {
        try {
            Employee emp = employeeProfileDAO.findById(dto.getEmployeeID());
            if (emp != null) {
                DBEntityAdapter.applyCompensation(emp, dto);
                employeeProfileDAO.update(emp);
                System.out.println("[HRMSDatabaseBridge] Compensation updated in DB for: " + dto.getEmployeeID());
            }
        } catch (Exception e) {
            System.out.println("[HRMSDatabaseBridge] Compensation update failed: " + e.getMessage());
        }
    }

    // ── Raw DAO accessors (for direct use in IntegratedMain / other bridges) ──

    public BenefitPlanDAO     getBenefitPlanDAO()      { return benefitPlanDAO; }
    public EnrollmentDAO      getEnrollmentDAO()       { return enrollmentDAO; }
    public EmployeeProfileDAO getEmployeeProfileDAO()  { return employeeProfileDAO; }
    public AuditLogDAO        getAuditLogDAO()         { return auditLogDAO; }
    public RepositoryFactory  getRepositoryFactory()   { return repoFactory; }

    // ── Health check ──────────────────────────────────────────────────────

    public boolean isHealthy() {
        try {
            // If RepositoryFactory is non-null and returned a repo, DB is reachable
            return repoFactory != null && repoFactory.getMultiCountryRepository() != null;
        } catch (Exception e) {
            return false;
        }
    }

    public void shutdown() {
        dbFacade.shutdown();
        System.out.println("[HRMSDatabaseBridge] Database connection closed.");
    }
}

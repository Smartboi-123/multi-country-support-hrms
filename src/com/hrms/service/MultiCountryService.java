package com.hrms.service;

import com.hrms.db.repositories.multicountry.*;
import com.hrms.designpatterns.adapter.*;
import com.hrms.designpatterns.factory.DTOFactory;
import com.hrms.designpatterns.observer.*;
import com.hrms.integration.IDBBridge;
import com.hrms.integration.IBenefitsBridge;
import com.hrms.repository.MultiCountryRepositoryImpl;

import java.util.List;

/**
 * MultiCountryService — Business Logic Layer
 *
 * Coordinates four layers:
 *   1. Repository       — data access (MultiCountryRepositoryImpl)
 *   2. Design Patterns  — Factory, Adapter, Observer
 *   3. Integration      — BenefitsSubsystemBridge (com.benefits.*)
 *                       — BenefitsEventBridge (cross-system observer)
 *
 * Two constructors:
 *   MultiCountryService()                          — standalone (in-memory only)
 *   MultiCountryService(BenefitsSubsystemBridge)   — integrated with Benefits subsystem
 */
public class MultiCountryService {

    // IMultiCountryRepository — DB-backed (JAR) when integrated, in-memory when standalone
    private final IMultiCountryRepository    repository;
    private final ComplianceManager          complianceManager;
    private final IPayrollTarget             payrollAdapter;

    // Optional bridges — null when running standalone
    private final IBenefitsBridge            benefitsBridge;
    private       IDBBridge                  dbBridge;       // set via setDatabaseBridge()

    // ── Standalone constructor ─────────────────────────────────────────────

    /** Use this when running without the Benefits subsystem */
    public MultiCountryService() {
        this(null);
    }

    // ── Integrated constructor ─────────────────────────────────────────────

    /**
     * Use this when integrated with Benefits_Administration.
     * Pass a pre-built BenefitsSubsystemBridge.
     *
     * The BenefitsEventBridge is also registered as a ComplianceObserver so
     * that every compliance/rate event our system fires also propagates to
     * the Benefits event bus (AuditEventListener, NotificationEventListener).
     */
    public MultiCountryService(IBenefitsBridge benefitsBridge) {
        this.complianceManager = new ComplianceManager();
        this.payrollAdapter    = new PayrollAdapter(new ExternalPayrollSystem());
        this.benefitsBridge    = benefitsBridge;
        this.repository        = new MultiCountryRepositoryImpl(); // in-memory fallback; replaced by setDatabaseBridge()

        // Core observers — always registered
        complianceManager.addObserver(new HRSystem());
        complianceManager.addObserver(new FinanceSystem());

        // Integration observer — only when Benefits subsystem is connected
        if (benefitsBridge != null) {
            System.out.println("[MultiCountryService] Benefits subsystem connected.");
        }
    }

    /**
     * Called by IntegratedMain after building BenefitsEventBridge separately,
     * so the bridge can be added to ComplianceManager explicitly.
     */
    /**
     * Injects the HRMSDatabaseBridge after construction.
     * Once set, methods like getBenefitPlans(), assignBenefitPlan(),
     * updateCompensation(), and getLiveEnrollments() read/write the real shared DB.
     */
    public void setDatabaseBridge(IDBBridge dbBridge) {
        this.dbBridge = dbBridge;
        System.out.println("[MultiCountryService] Shared HRMS database connected.");
    }

    /** Register BenefitsEventBridge as a ComplianceObserver (accepts any ComplianceObserver) */
    public void registerBenefitsEventBridge(ComplianceObserver bridge) {
        complianceManager.addObserver(bridge);
        System.out.println("[MultiCountryService] BenefitsEventBridge registered as compliance observer.");
    }

    // ══════════════════════════════════════════════════════════════════
    // MODULE 1: HR POLICIES
    // ══════════════════════════════════════════════════════════════════

    public HRPolicyDTO getHRPolicy(String countryCode) {
        return repository.getHRPolicy(countryCode);
    }

    /** Factory Pattern: DTO created centrally in DTOFactory */
    public void createHRPolicy(String countryCode, String policyName) {
        HRPolicyDTO policy = DTOFactory.createHRPolicy(countryCode, policyName);
        repository.createHRPolicy(policy);
    }

    public void updateHRPolicy(HRPolicyDTO policy) {
        repository.updateHRPolicy(policy);
    }

    public List<EmploymentTypeDTO> getEmploymentTypes(String countryCode) {
        return repository.getEmploymentTypes(countryCode);
    }

    public void configureWorkingHours(String countryCode, int hpd, int dpw) {
        repository.configureWorkingHours(countryCode, new WorkingHoursDTO(countryCode, hpd, dpw));
    }

    public void configureOvertimeRules(String countryCode, double rate, int maxHours) {
        repository.configureOvertimeRules(countryCode, new OvertimeDTO(countryCode, rate, maxHours));
    }

    // ══════════════════════════════════════════════════════════════════
    // MODULE 2: PAYROLL & CURRENCY
    // ══════════════════════════════════════════════════════════════════

    public PayrollDTO getPayrollDetails(String employeeID, String countryCode) {
        return repository.getPayrollDetails(employeeID, countryCode);
    }

    /** Adapter Pattern: fetches from ExternalPayrollSystem via PayrollAdapter */
    public PayrollDTO getPayrollFromExternalSystem(String employeeID, String countryCode) {
        return payrollAdapter.getPayrollForEmployee(employeeID, countryCode);
    }

    public void processPayroll(String countryCode, String period) {
        repository.processPayroll(countryCode, period);
    }

    public ExchangeRateDTO getExchangeRate(String from, String to) {
        return repository.getExchangeRate(from, to);
    }

    /**
     * Observer Pattern: updating rate notifies HRSystem, FinanceSystem,
     * AND (when integrated) BenefitsEventBridge → Benefits audit/notification listeners.
     */
    public void updateExchangeRate(String from, String to, double rate) {
        ExchangeRateDTO dto = DTOFactory.createExchangeRate(from, to, rate);
        repository.updateExchangeRate(dto);
        complianceManager.notifyExchangeRateChange(from, to, rate);
    }

    public TaxRegimeDTO getTaxRules(String countryCode) {
        return repository.getTaxRules(countryCode);
    }

    public void applyDeductions(String employeeID) {
        repository.applyDeductions(employeeID);
    }

    public ReportDTO generateGlobalPayrollReport() {
        return repository.generateGlobalPayrollReport();
    }

    // ══════════════════════════════════════════════════════════════════
    // MODULE 3: LANGUAGE & LOCALE
    // ══════════════════════════════════════════════════════════════════

    public LocaleDTO getLocale(String localeCode) {
        return repository.getLocale(localeCode);
    }

    public void updateLocale(LocaleDTO locale) {
        repository.updateLocale(locale);
    }

    public List<LanguagePackDTO> getSupportedLanguages(String countryCode) {
        return repository.getSupportedLanguages(countryCode);
    }

    public void setUserLanguage(String employeeID, String languageCode) {
        repository.setUserLanguage(employeeID, languageCode);
    }

    public CalendarDTO getRegionalCalendar(String countryCode) {
        return repository.getRegionalCalendar(countryCode);
    }

    public void updateDateFormat(String countryCode, String format) {
        repository.updateDateFormat(countryCode, format);
    }

    // ══════════════════════════════════════════════════════════════════
    // MODULE 4: COMPLIANCE
    // ══════════════════════════════════════════════════════════════════

    public ComplianceDTO getComplianceStatus(String countryCode) {
        return repository.getComplianceStatus(countryCode);
    }

    /**
     * Observer Pattern fires here.
     * When integrated: BenefitsEventBridge forwards the event to
     * Benefits' AuditEventListener (logs it) and NotificationEventListener
     * (sends notification to the employee/HR).
     */
    public void updateCompliance(String countryCode, String status, String notes) {
        ComplianceDTO dto = DTOFactory.createCompliance(countryCode);
        dto.setStatus(status);
        dto.setNotes(notes);
        repository.updateCompliance(countryCode, dto);
        complianceManager.notifyComplianceUpdate(countryCode, status);
    }

    public List<PolicyDTO> getLegalPolicies(String countryCode) {
        return repository.getLegalPolicies(countryCode);
    }

    public void updatePolicy(String policyID, String status) {
        repository.updatePolicy(policyID, status);
    }

    public ReportDTO generateComplianceReport(String countryCode) {
        return repository.generateComplianceReport(countryCode);
    }

    public void autoUpdateLegalChanges(String countryCode) {
        repository.autoUpdateLegalChanges(countryCode);
        complianceManager.notifyLegalUpdate(countryCode);
    }

    // ══════════════════════════════════════════════════════════════════
    // MODULE 5: ANALYTICS
    // ══════════════════════════════════════════════════════════════════

    public AnalyticsDTO getGlobalWorkforceMetrics() {
        return repository.getGlobalWorkforceMetrics();
    }

    public AnalyticsDTO getCountrySpecificMetrics(String countryCode) {
        return repository.getCountrySpecificMetrics(countryCode);
    }

    public void generateAnalyticsDashboard() {
        repository.generateAnalyticsDashboard();
    }

    public void compareRegions(String cc1, String cc2) {
        repository.compareRegions(cc1, cc2);
    }

    // ══════════════════════════════════════════════════════════════════
    // MODULE 6: BENEFITS & COMPENSATION
    // (Integration: tries BenefitsSubsystemBridge first, falls back to in-memory)
    // ══════════════════════════════════════════════════════════════════

    /**
     * Returns benefit plans.
     * Priority: 1. Shared DB (HRMSDatabaseBridge)
     *           2. Benefits_Administration facade (BenefitsSubsystemBridge)
     *           3. In-memory fallback
     */
    public List<BenefitPlanDTO> getBenefitPlans(String countryCode) {
        if (dbBridge != null) {
            List<BenefitPlanDTO> plans = dbBridge.getBenefitPlansAsDTO(countryCode);
            if (!plans.isEmpty()) {
                System.out.println("[Service] Benefit plans from shared DB: " + plans.size());
                return plans;
            }
        }
        if (benefitsBridge != null) {
            List<BenefitPlanDTO> plans = benefitsBridge.getBenefitPlans(countryCode);
            if (!plans.isEmpty()) return plans;
        }
        return repository.getBenefitPlans(countryCode);
    }

    /**
     * Assigns benefit plan to employee.
     * Priority: 1. Write enrollment to shared DB
     *           2. Also call Benefits EnrollmentFacade (eligibility + event)
     *           3. In-memory update
     */
    public void assignBenefitPlan(String employeeID, String planID) {
        repository.assignBenefitPlan(employeeID, planID);
        if (dbBridge != null) {
            try {
                int planIdInt = Integer.parseInt(planID);
                dbBridge.saveEnrollment(employeeID, planIdInt);
            } catch (NumberFormatException e) {
                System.out.println("[Service] planID not numeric, skipping DB enrollment write.");
            }
        }
        if (benefitsBridge != null) {
            benefitsBridge.enrollEmployee(employeeID, planID);
        }
    }

    /**
     * Returns compensation — from real DB employee record if available.
     */
    public CompensationDTO getCompensationDetails(String employeeID) {
        if (dbBridge != null) {
            CompensationDTO dto = dbBridge.getCompensationForEmployee(employeeID);
            if (dto != null) return dto;
        }
        return repository.getCompensationDetails(employeeID);
    }

    /**
     * Updates compensation in:
     *   1. Shared DB employee record (HRMSDatabaseBridge)
     *   2. Benefits EmployeeProfile (BenefitsSubsystemBridge) — keeps SalaryBandStrategy current
     *   3. In-memory fallback
     */
    public void updateCompensation(String employeeID, double base, double bonus, String currency) {
        CompensationDTO dto = new CompensationDTO(employeeID, base, bonus, currency);
        repository.updateCompensation(dto);
        if (dbBridge != null) {
            dbBridge.updateEmployeeCompensation(dto);
        }
        if (benefitsBridge != null) {
            benefitsBridge.syncEmployeeProfile(dto);
        }
    }

    public void ensurePayEquity() {
        repository.ensurePayEquity();
    }

    // ── Benefits integration query methods ────────────────────────────────

    /** Returns enrollment records — shared DB first, Benefits facade second */
    public List<String> getLiveEnrollments(String employeeID) {
        if (dbBridge != null) {
            List<String> rows = dbBridge.getEnrollmentsForEmployee(employeeID);
            if (!rows.isEmpty()) return rows;
        }
        if (benefitsBridge != null) return benefitsBridge.getEnrollmentsForEmployee(employeeID);
        return List.of("(No DB bridge connected — run in integrated mode)");
    }

    /** Returns all enrollments — shared DB first, Benefits facade second */
    public List<String> getAllLiveEnrollments() {
        if (dbBridge != null) {
            List<String> rows = dbBridge.getAllEnrollments();
            if (!rows.isEmpty()) return rows;
        }
        if (benefitsBridge != null) return benefitsBridge.getAllEnrollments();
        return List.of("(No DB bridge connected)");
    }

    /** Checks eligibility via Benefits EligibilityService (uses Strategy pattern) */
    public boolean checkBenefitsEligibility(String employeeID, String planID) {
        if (benefitsBridge != null) return benefitsBridge.checkEligibility(employeeID, planID);
        return true; // default: eligible when standalone
    }

    // ══════════════════════════════════════════════════════════════════
    // MODULE 7: MOBILITY & TRANSFERS
    // ══════════════════════════════════════════════════════════════════

    public void initiateTransfer(String employeeID, String from, String to) {
        repository.initiateTransfer(employeeID, from, to);
    }

    public MobilityDTO getMobilityDetails(String employeeID) {
        return repository.getMobilityDetails(employeeID);
    }

    public void manageVisa(String employeeID, String visaType, String expiry) {
        VisaDTO visa = DTOFactory.createVisa(employeeID, visaType, expiry);
        repository.manageVisa(employeeID, visa);
    }

    public void trackRelocationBenefits(String employeeID) {
        repository.trackRelocationBenefits(employeeID);
    }

    public void planSuccession(String employeeID) {
        repository.planSuccession(employeeID);
    }

    // ══════════════════════════════════════════════════════════════════
    // MODULE 8: ADMIN CONTROL
    // ══════════════════════════════════════════════════════════════════

    public void enableGlobalPolicy(String policyID) {
        repository.enableGlobalPolicy(policyID);
    }

    public void overrideLocalPolicy(String countryCode, String policyID) {
        repository.overrideLocalPolicy(countryCode, policyID);
    }

    public boolean validateAccess(String userID, String countryCode) {
        return repository.validateAccess(userID, countryCode);
    }

    public void assignRegionalAdmin(String employeeID, String countryCode) {
        repository.assignRegionalAdmin(employeeID, countryCode);
    }
}

package com.hrms.integration;

import com.benefits.catalog.facade.BenefitsCatalogFacade;
import com.benefits.catalog.model.BenefitPlan;
import com.benefits.eligibility.exception.EligibilityCheckFailedException;
import com.benefits.eligibility.exception.NotEligibleForPlanException;
import com.benefits.enrollment.facade.EnrollmentFacade;
import com.benefits.enrollment.model.Enrollment;
import com.benefits.facade.BenefitsProfileFacade;
import com.hrms.db.repositories.multicountry.BenefitPlanDTO;
import com.hrms.db.repositories.multicountry.CompensationDTO;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * ═══════════════════════════════════════════════════════════════
 * INTEGRATION BRIDGE — BenefitsSubsystemBridge
 * ═══════════════════════════════════════════════════════════════
 *
 * This is the primary integration point between:
 *   • Our MultiCountry HRMS  (com.hrms.*)
 *   • Benefits Administration (com.benefits.*)
 *
 * It wraps three Benefits facades:
 *   1. BenefitsCatalogFacade  — plan browsing
 *   2. EnrollmentFacade       — enrollment submission & queries
 *   3. BenefitsProfileFacade  — employee profile sync
 *
 * WHY: MultiCountryService should not directly depend on Benefits
 *      subsystem internals. This bridge provides a clean API so
 *      MultiCountryService only knows about our own DTOs.
 *      (Facade + Adapter principle combined.)
 * ═══════════════════════════════════════════════════════════════
 */
public class BenefitsSubsystemBridge implements IBenefitsBridge {

    private final BenefitsCatalogFacade  catalogFacade;
    private final EnrollmentFacade       enrollmentFacade;
    private final BenefitsProfileFacade  profileFacade;

    /**
     * Constructor — receives pre-built facades from the Benefits subsystem.
     * In the Benefits project, these facades are built in Main.java.
     * We accept them here so both systems share the same instances.
     */
    public BenefitsSubsystemBridge(BenefitsCatalogFacade catalogFacade,
                                   EnrollmentFacade enrollmentFacade,
                                   BenefitsProfileFacade profileFacade) {
        this.catalogFacade    = catalogFacade;
        this.enrollmentFacade = enrollmentFacade;
        this.profileFacade    = profileFacade;
        System.out.println("[BenefitsSubsystemBridge] Initialized — connected to Benefits subsystem.");
    }

    // ── Benefit Plans ──────────────────────────────────────────────────────

    /**
     * Fetches all benefit plans from the Benefits catalog and converts them to
     * our BenefitPlanDTO format using BenefitPlanAdapter.
     *
     * Called by MultiCountryService.getBenefitPlans(countryCode).
     */
    public List<BenefitPlanDTO> getBenefitPlans(String countryCode) {
        List<BenefitPlanDTO> result = new ArrayList<>();
        try {
            List<BenefitPlan> plans = catalogFacade.getAllPlans();
            for (BenefitPlan plan : plans) {
                // Adapter Pattern: converts BenefitPlan → BenefitPlanDTO
                result.add(BenefitPlanAdapter.toDTO(plan, countryCode));
            }
            System.out.println("[Bridge] Fetched " + result.size()
                + " plans from Benefits catalog for country: " + countryCode);
        } catch (Exception e) {
            System.out.println("[Bridge] Could not fetch plans from Benefits catalog: " + e.getMessage());
        }
        return result;
    }

    /**
     * Fetches a specific plan by ID from the Benefits catalog.
     */
    public BenefitPlanDTO getBenefitPlanById(String planId, String countryCode) {
        try {
            BenefitPlan plan = catalogFacade.getPlan(planId);
            return BenefitPlanAdapter.toDTO(plan, countryCode);
        } catch (Exception e) {
            System.out.println("[Bridge] Plan not found in Benefits catalog: " + planId);
            return null;
        }
    }

    // ── Enrollment ─────────────────────────────────────────────────────────

    /**
     * Submits an enrollment request through the Benefits EnrollmentFacade.
     * This triggers:
     *   1. Eligibility check (Strategy pattern in Benefits subsystem)
     *   2. Enrollment persistence
     *   3. EnrollmentApprovedEvent published to BenefitsEventPublisher
     *      → which triggers AuditEventListener and NotificationEventListener
     *
     * Called by MultiCountryService.assignBenefitPlan().
     *
     * @return true if enrollment succeeded, false if ineligible or error
     */
    public boolean enrollEmployee(String employeeId, String planId) {
        try {
            Enrollment enrollment = enrollmentFacade.submitEnrollment(
                employeeId,
                planId,
                "None",          // dependentInfo — no dependents by default
                "MultiCountryService"  // submittedBy — our system name
            );
            System.out.println("[Bridge] Enrollment submitted: "
                + enrollment.getEnrollmentId()
                + " | Status: " + enrollment.getStatus());
            return true;
        } catch (NotEligibleForPlanException e) {
            System.out.println("[Bridge] Employee " + employeeId
                + " not eligible for plan " + planId + ": " + e.getMessage());
            return false;
        } catch (EligibilityCheckFailedException e) {
            System.out.println("[Bridge] Eligibility check failed: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.out.println("[Bridge] Enrollment error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks eligibility without enrolling.
     * Used by MultiCountryService compliance checks.
     */
    public boolean checkEligibility(String employeeId, String planId) {
        try {
            return enrollmentFacade.checkEligibility(employeeId, planId);
        } catch (Exception e) {
            System.out.println("[Bridge] Eligibility check error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns all enrollments for an employee from the Benefits subsystem.
     * Converted to a display-friendly string list for the MultiCountry UI.
     */
    public List<String> getEnrollmentsForEmployee(String employeeId) {
        List<String> result = new ArrayList<>();
        try {
            Collection<Enrollment> enrollments =
                enrollmentFacade.getEnrollmentsForEmployee(employeeId);
            for (Enrollment e : enrollments) {
                result.add("Plan: " + e.getPlanId()
                    + " | Status: " + e.getStatus()
                    + " | Enrolled: " + e.getEnrollmentDate());
            }
        } catch (Exception e) {
            System.out.println("[Bridge] Could not fetch enrollments: " + e.getMessage());
        }
        return result;
    }

    /**
     * Returns all enrollments across the system (for admin reporting).
     */
    public List<String> getAllEnrollments() {
        List<String> result = new ArrayList<>();
        try {
            Collection<Enrollment> all = enrollmentFacade.getAllEnrollments();
            for (Enrollment e : all) {
                result.add("Emp: " + e.getEmployeeId()
                    + " | Plan: " + e.getPlanId()
                    + " | Status: " + e.getStatus()
                    + " | By: " + e.getSubmittedBy());
            }
        } catch (Exception e) {
            System.out.println("[Bridge] Could not fetch all enrollments: " + e.getMessage());
        }
        return result;
    }

    // ── Employee Profile Sync ──────────────────────────────────────────────

    /**
     * Syncs compensation data from MultiCountry into the Benefits employee profile.
     * Called after updateCompensation() so Benefits eligibility strategies
     * (SalaryBandEligibilityStrategy) have up-to-date salary info.
     *
     * @param compensation our CompensationDTO
     */
    public void syncEmployeeProfile(CompensationDTO compensation) {
        try {
            // Retrieve existing profile and update the enrollment history note
            var profile = profileFacade.getProfile(compensation.getEmployeeID());
            profile.setBenefitEnrollmentHistory(
                "Salary updated via MultiCountry: "
                + compensation.getCurrency() + " " + compensation.getBaseSalary()
                + " | Bonus: " + compensation.getBonus()
            );
            profileFacade.updateProfile(
                profile.getEmployeeId(),
                profile.getFirstName(),
                profile.getLastName(),
                profile.getEmail(),
                profile.getDepartment(),
                profile.getDesignation(),
                profile.getEmploymentType(),
                profile.isEligibilityStatus(),
                profile.getBenefitEnrollmentHistory()
            );
            System.out.println("[Bridge] Employee profile synced for: "
                + compensation.getEmployeeID());
        } catch (Exception e) {
            System.out.println("[Bridge] Profile sync skipped (profile may not exist): "
                + e.getMessage());
        }
    }
}

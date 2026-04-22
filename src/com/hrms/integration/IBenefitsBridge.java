package com.hrms.integration;

import com.hrms.db.repositories.multicountry.BenefitPlanDTO;
import com.hrms.db.repositories.multicountry.CompensationDTO;

import java.util.List;

/**
 * IBenefitsBridge — decouples MultiCountryService from com.benefits.* imports.
 *
 * MultiCountryService depends only on THIS interface (no com.benefits.* imports).
 * BenefitsSubsystemBridge implements this when the Benefits subsystem is present.
 *
 * WHY: Allows standalone compilation without Benefits_Administration on the classpath.
 *      Open/Closed Principle — add a new bridge implementation without touching the service.
 */
public interface IBenefitsBridge {

    /** Fetch live benefit plans from Benefits catalog, mapped to our DTO */
    List<BenefitPlanDTO> getBenefitPlans(String countryCode);

    /** Get a specific plan by ID */
    BenefitPlanDTO getBenefitPlanById(String planId, String countryCode);

    /** Submit enrollment through Benefits EnrollmentFacade; returns true on success */
    boolean enrollEmployee(String employeeId, String planId);

    /** Check eligibility only (Strategy pattern in Benefits subsystem) */
    boolean checkEligibility(String employeeId, String planId);

    /** Get enrollment records for one employee */
    List<String> getEnrollmentsForEmployee(String employeeId);

    /** Get all enrollments (admin view) */
    List<String> getAllEnrollments();

    /** Sync updated compensation data into Benefits EmployeeProfile */
    void syncEmployeeProfile(CompensationDTO compensation);
}

package com.hrms.integration;

import com.hrms.db.repositories.multicountry.BenefitPlanDTO;
import com.hrms.db.repositories.multicountry.CompensationDTO;

import java.util.List;

/**
 * IDBBridge — decouples MultiCountryService from the JAR's classes.
 *
 * MultiCountryService holds an IDBBridge field (no com.hrms.db.* imports).
 * HRMSDatabaseBridge implements this interface and depends on the JAR.
 *
 * Standalone compile: only IDBBridge.java needed — no JAR on classpath.
 * Integrated compile: HRMSDatabaseBridge provides the real implementation.
 */
public interface IDBBridge {

    /** Returns benefit plans from the shared DB mapped to our DTO */
    List<BenefitPlanDTO> getBenefitPlansAsDTO(String countryCode);

    /** Saves an enrollment record to the shared DB */
    boolean saveEnrollment(String empId, int planId);

    /** Returns enrollment records for one employee as display strings */
    List<String> getEnrollmentsForEmployee(String empId);

    /** Returns all enrollment records as display strings */
    List<String> getAllEnrollments();

    /** Returns compensation for an employee from the shared DB */
    CompensationDTO getCompensationForEmployee(String empId);

    /** Updates an employee's compensation in the shared DB */
    void updateEmployeeCompensation(CompensationDTO dto);

    /** True if the DB connection is alive */
    boolean isHealthy();

    /** Cleanly closes the DB connection */
    void shutdown();
}

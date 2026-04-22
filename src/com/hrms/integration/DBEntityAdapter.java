package com.hrms.integration;

import com.hrms.db.entities.BenefitEnrollment;
import com.hrms.db.entities.BenefitPlan;
import com.hrms.db.entities.Employee;
import com.hrms.db.repositories.multicountry.*;

import java.time.LocalDate;
import java.util.List;

/**
 * DBEntityAdapter — converts JAR Hibernate entities ↔ our DTOs.
 *
 * WHY: The shared database uses Hibernate entity classes
 *      (com.hrms.db.entities.*). Our service layer uses DTOs
 *      (com.hrms.db.repositories.multicountry.*).
 *      This adapter keeps the boundary clean.
 *
 * Converts:
 *   BenefitPlan   entity → BenefitPlanDTO
 *   BenefitEnrollment → display String
 *   Employee      entity → PayrollDTO, CompensationDTO, AnalyticsDTO
 */
public class DBEntityAdapter {

    // ── BenefitPlan entity → BenefitPlanDTO ──────────────────────────────

    public static BenefitPlanDTO toBenefitPlanDTO(BenefitPlan entity, String countryCode) {
        if (entity == null) return null;
        return new BenefitPlanDTO(
            String.valueOf(entity.getPlanId()),
            entity.getPlanName(),
            countryCode,
            entity.getPlanType()
                + " | " + entity.getCoverageDetails()
                + " | Limit: " + entity.getCoverageLimit()
                + " | Provider: " + entity.getProviderName()
                + " | Cost: " + entity.getCost()
        );
    }

    // ── Employee entity → PayrollDTO ──────────────────────────────────────

    public static PayrollDTO toPayrollDTO(Employee emp, String payrollPeriod) {
        if (emp == null) return null;
        double base    = emp.getBasicPay() != null ? emp.getBasicPay() : 0.0;
        String currency = emp.getCurrencyCode() != null ? emp.getCurrencyCode() : "USD";
        // Estimate net as base minus a rough tax deduction (real logic is in PayrollRepositoryImpl)
        double net = base * 0.85;
        return new PayrollDTO(
            emp.getEmpId(),
            emp.getCountryCode(),
            base,
            currency,
            payrollPeriod,
            net
        );
    }

    // ── Employee entity → CompensationDTO ────────────────────────────────

    public static CompensationDTO toCompensationDTO(Employee emp) {
        if (emp == null) return null;
        double base = emp.getBasicPay() != null ? emp.getBasicPay() : 0.0;
        String currency = emp.getCurrencyCode() != null ? emp.getCurrencyCode() : "USD";
        return new CompensationDTO(emp.getEmpId(), base, 0.0, currency);
    }

    // ── Employee entity → TaxRegimeDTO ───────────────────────────────────

    public static TaxRegimeDTO toTaxRegimeDTO(Employee emp) {
        if (emp == null) return null;
        String countryCode = emp.getCountryCode() != null ? emp.getCountryCode() : "N/A";
        String regime      = emp.getTaxRegime()   != null ? emp.getTaxRegime()   : "Unknown";
        return new TaxRegimeDTO(countryCode, 0.0, regime);
    }

    // ── Employee list → AnalyticsDTO ─────────────────────────────────────

    public static AnalyticsDTO toAnalyticsDTO(List<Employee> employees, String scope) {
        if (employees == null || employees.isEmpty())
            return new AnalyticsDTO(scope, 0, 0, 0);
        int    total   = employees.size();
        double avgPay  = employees.stream()
            .filter(e -> e.getBasicPay() != null)
            .mapToDouble(Employee::getBasicPay)
            .average().orElse(0);
        return new AnalyticsDTO(scope, total, avgPay, 7.5); // 7.5% default turnover
    }

    // ── BenefitEnrollment entity → display string ─────────────────────────

    public static String toEnrollmentDisplay(BenefitEnrollment e) {
        if (e == null) return "";
        return "Emp: " + e.getEmpId()
            + " | Plan: " + e.getPlanId()
            + " | Status: " + e.getEnrollmentStatus()
            + " | Date: "   + e.getEnrollmentDate();
    }

    // ── CompensationDTO → Employee (partial update) ───────────────────────

    /**
     * Applies compensation DTO values onto an existing Employee entity.
     * Used when syncing MultiCountry compensation updates to the shared DB.
     */
    public static void applyCompensation(Employee emp, CompensationDTO dto) {
        if (emp == null || dto == null) return;
        emp.setBasicPay(dto.getBaseSalary());
        emp.setCurrencyCode(dto.getCurrency());
    }
}

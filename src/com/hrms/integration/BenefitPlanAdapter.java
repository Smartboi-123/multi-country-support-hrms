package com.hrms.integration;

import com.benefits.catalog.model.BenefitPlan;
import com.hrms.db.repositories.multicountry.BenefitPlanDTO;

/**
 * ═══════════════════════════════════════════════════════════════
 * ADAPTER PATTERN — BenefitPlanAdapter
 * ═══════════════════════════════════════════════════════════════
 *
 * WHY: The Benefits_Administration subsystem (com.benefits.*) uses its
 *      own BenefitPlan interface. Our MultiCountry system uses BenefitPlanDTO.
 *      This adapter converts between the two so neither system needs to change.
 *
 * DIRECTION: com.benefits.catalog.model.BenefitPlan → BenefitPlanDTO
 * ═══════════════════════════════════════════════════════════════
 */
public class BenefitPlanAdapter {

    /**
     * Converts a Benefits subsystem BenefitPlan → our BenefitPlanDTO.
     * Called when the BenefitsSubsystemBridge fetches plans from BenefitsCatalogFacade.
     *
     * @param plan      BenefitPlan from com.benefits subsystem
     * @param countryCode  country context (Benefits plans are not country-scoped, so we inject it)
     * @return BenefitPlanDTO compatible with MultiCountry system
     */
    public static BenefitPlanDTO toDTO(BenefitPlan plan, String countryCode) {
        return new BenefitPlanDTO(
            plan.getPlanId(),
            plan.getPlanName(),
            countryCode,
            plan.getCoverageDetails()
                + " | Limit: " + plan.getCoverageLimit()
                + " | Provider: " + plan.getProviderName()
                + " | Cost: " + plan.getBaseCost()
        );
    }

    /**
     * Reverse direction: creates a parameter map string from our DTO.
     * Used when sending data back to the Benefits subsystem.
     * (Benefits uses its own factory, so we extract what it needs.)
     */
    public static String toPlanDescription(BenefitPlanDTO dto) {
        return "Plan [" + dto.getPlanID() + "] " + dto.getPlanName()
            + " | Country: " + dto.getCountryCode()
            + " | " + dto.getDescription();
    }
}

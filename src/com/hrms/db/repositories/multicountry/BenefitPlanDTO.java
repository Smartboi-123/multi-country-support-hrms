package com.hrms.db.repositories.multicountry;

/** DTO for employee benefit plans per country */
public class BenefitPlanDTO {
    private String planID;
    private String planName;
    private String countryCode;
    private String description;

    public BenefitPlanDTO() {}

    public BenefitPlanDTO(String planID, String planName, String countryCode, String description) {
        this.planID      = planID;
        this.planName    = planName;
        this.countryCode = countryCode;
        this.description = description;
    }

    public String getPlanID()                { return planID; }
    public void setPlanID(String v)          { this.planID = v; }

    public String getPlanName()              { return planName; }
    public void setPlanName(String v)        { this.planName = v; }

    public String getCountryCode()           { return countryCode; }
    public void setCountryCode(String v)     { this.countryCode = v; }

    public String getDescription()           { return description; }
    public void setDescription(String v)     { this.description = v; }

    @Override
    public String toString() {
        return "[BenefitPlan] " + planID + " | " + planName + " | " + countryCode;
    }
}

package com.hrms.db.repositories.multicountry;

/** DTO for HR Policy data per country */
public class HRPolicyDTO {
    private String countryCode;
    private String policyName;
    private String description;
    private String effectiveDate;

    public HRPolicyDTO() {}

    public HRPolicyDTO(String countryCode, String policyName, String description, String effectiveDate) {
        this.countryCode = countryCode;
        this.policyName = policyName;
        this.description = description;
        this.effectiveDate = effectiveDate;
    }

    public String getCountryCode()            { return countryCode; }
    public void setCountryCode(String v)      { this.countryCode = v; }

    public String getPolicyName()             { return policyName; }
    public void setPolicyName(String v)       { this.policyName = v; }

    public String getDescription()            { return description; }
    public void setDescription(String v)      { this.description = v; }

    public String getEffectiveDate()          { return effectiveDate; }
    public void setEffectiveDate(String v)    { this.effectiveDate = v; }

    @Override
    public String toString() {
        return "[HRPolicy] " + countryCode + " | " + policyName + " | " + effectiveDate;
    }
}

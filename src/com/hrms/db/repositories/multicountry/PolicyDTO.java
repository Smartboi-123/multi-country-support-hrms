package com.hrms.db.repositories.multicountry;

/** DTO for a legal/HR policy record */
public class PolicyDTO {
    private String policyID;
    private String policyName;
    private String status;       // e.g. Active, Inactive, Pending
    private String countryCode;

    public PolicyDTO() {}

    public PolicyDTO(String policyID, String policyName, String status, String countryCode) {
        this.policyID   = policyID;
        this.policyName = policyName;
        this.status     = status;
        this.countryCode = countryCode;
    }

    public String getPolicyID()              { return policyID; }
    public void setPolicyID(String v)        { this.policyID = v; }

    public String getPolicyName()            { return policyName; }
    public void setPolicyName(String v)      { this.policyName = v; }

    public String getStatus()                { return status; }
    public void setStatus(String v)          { this.status = v; }

    public String getCountryCode()           { return countryCode; }
    public void setCountryCode(String v)     { this.countryCode = v; }

    @Override
    public String toString() {
        return "[Policy] " + policyID + " | " + policyName + " | " + status;
    }
}

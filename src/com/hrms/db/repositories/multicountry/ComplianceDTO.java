package com.hrms.db.repositories.multicountry;

/** DTO for compliance/legal status per country */
public class ComplianceDTO {
    private String countryCode;
    private String status;        // e.g. Compliant, Non-Compliant, Under Review
    private String lastAuditDate;
    private String notes;

    public ComplianceDTO() {}

    public ComplianceDTO(String countryCode, String status, String lastAuditDate, String notes) {
        this.countryCode   = countryCode;
        this.status        = status;
        this.lastAuditDate = lastAuditDate;
        this.notes         = notes;
    }

    public String getCountryCode()           { return countryCode; }
    public void setCountryCode(String v)     { this.countryCode = v; }

    public String getStatus()                { return status; }
    public void setStatus(String v)          { this.status = v; }

    public String getLastAuditDate()         { return lastAuditDate; }
    public void setLastAuditDate(String v)   { this.lastAuditDate = v; }

    public String getNotes()                 { return notes; }
    public void setNotes(String v)           { this.notes = v; }

    @Override
    public String toString() {
        return "[Compliance] " + countryCode + " | " + status + " | Audit: " + lastAuditDate;
    }
}

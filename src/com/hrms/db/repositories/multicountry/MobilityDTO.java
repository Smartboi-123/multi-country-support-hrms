package com.hrms.db.repositories.multicountry;

/** DTO for employee cross-border transfer/mobility details */
public class MobilityDTO {
    private String employeeID;
    private String fromCountry;
    private String toCountry;
    private String status;   // e.g. Initiated, In-Progress, Completed

    public MobilityDTO() {}

    public MobilityDTO(String employeeID, String fromCountry, String toCountry, String status) {
        this.employeeID  = employeeID;
        this.fromCountry = fromCountry;
        this.toCountry   = toCountry;
        this.status      = status;
    }

    public String getEmployeeID()            { return employeeID; }
    public void setEmployeeID(String v)      { this.employeeID = v; }

    public String getFromCountry()           { return fromCountry; }
    public void setFromCountry(String v)     { this.fromCountry = v; }

    public String getToCountry()             { return toCountry; }
    public void setToCountry(String v)       { this.toCountry = v; }

    public String getStatus()                { return status; }
    public void setStatus(String v)          { this.status = v; }

    @Override
    public String toString() {
        return "[Mobility] EMP:" + employeeID + " | " + fromCountry + " → " + toCountry + " | " + status;
    }
}

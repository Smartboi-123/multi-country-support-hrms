package com.hrms.db.repositories.multicountry;

/** DTO for employee visa/immigration details */
public class VisaDTO {
    private String employeeID;
    private String visaType;    // e.g. Work Permit, Business Visa
    private String expiryDate;
    private String status;      // e.g. Valid, Expired, Pending

    public VisaDTO() {}

    public VisaDTO(String employeeID, String visaType, String expiryDate, String status) {
        this.employeeID = employeeID;
        this.visaType   = visaType;
        this.expiryDate = expiryDate;
        this.status     = status;
    }

    public String getEmployeeID()            { return employeeID; }
    public void setEmployeeID(String v)      { this.employeeID = v; }

    public String getVisaType()              { return visaType; }
    public void setVisaType(String v)        { this.visaType = v; }

    public String getExpiryDate()            { return expiryDate; }
    public void setExpiryDate(String v)      { this.expiryDate = v; }

    public String getStatus()                { return status; }
    public void setStatus(String v)          { this.status = v; }

    @Override
    public String toString() {
        return "[Visa] EMP:" + employeeID + " | " + visaType + " | Expiry: " + expiryDate + " | " + status;
    }
}

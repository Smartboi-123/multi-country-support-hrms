package com.hrms.db.repositories.multicountry;

/** DTO for employment type classifications per country */
public class EmploymentTypeDTO {
    private String countryCode;
    private String type;        // e.g. Full-Time, Part-Time, Contract
    private String description;

    public EmploymentTypeDTO() {}

    public EmploymentTypeDTO(String countryCode, String type, String description) {
        this.countryCode = countryCode;
        this.type = type;
        this.description = description;
    }

    public String getCountryCode()         { return countryCode; }
    public void setCountryCode(String v)   { this.countryCode = v; }

    public String getType()                { return type; }
    public void setType(String v)          { this.type = v; }

    public String getDescription()         { return description; }
    public void setDescription(String v)   { this.description = v; }

    @Override
    public String toString() {
        return "[EmploymentType] " + countryCode + " | " + type;
    }
}

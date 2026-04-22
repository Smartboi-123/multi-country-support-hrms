package com.hrms.db.repositories.multicountry;

/** DTO for tax regime rules per country */
public class TaxRegimeDTO {
    private String countryCode;
    private double taxRate;       // percentage, e.g. 30.0
    private String regimeType;    // e.g. Progressive, Flat

    public TaxRegimeDTO() {}

    public TaxRegimeDTO(String countryCode, double taxRate, String regimeType) {
        this.countryCode = countryCode;
        this.taxRate     = taxRate;
        this.regimeType  = regimeType;
    }

    public String getCountryCode()          { return countryCode; }
    public void setCountryCode(String v)    { this.countryCode = v; }

    public double getTaxRate()              { return taxRate; }
    public void setTaxRate(double v)        { this.taxRate = v; }

    public String getRegimeType()           { return regimeType; }
    public void setRegimeType(String v)     { this.regimeType = v; }

    @Override
    public String toString() {
        return "[TaxRegime] " + countryCode + " | " + regimeType + " @ " + taxRate + "%";
    }
}

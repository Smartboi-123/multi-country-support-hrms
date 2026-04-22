package com.hrms.db.repositories.multicountry;

/** DTO for overtime rules per country */
public class OvertimeDTO {
    private String countryCode;
    private double overtimeRate;     // multiplier, e.g. 1.5x
    private int    maxOvertimeHours; // per week

    public OvertimeDTO() {}

    public OvertimeDTO(String countryCode, double overtimeRate, int maxOvertimeHours) {
        this.countryCode = countryCode;
        this.overtimeRate = overtimeRate;
        this.maxOvertimeHours = maxOvertimeHours;
    }

    public String getCountryCode()            { return countryCode; }
    public void setCountryCode(String v)      { this.countryCode = v; }

    public double getOvertimeRate()           { return overtimeRate; }
    public void setOvertimeRate(double v)     { this.overtimeRate = v; }

    public int getMaxOvertimeHours()          { return maxOvertimeHours; }
    public void setMaxOvertimeHours(int v)    { this.maxOvertimeHours = v; }

    @Override
    public String toString() {
        return "[Overtime] " + countryCode + " | Rate: " + overtimeRate + "x | Max: " + maxOvertimeHours + "h/week";
    }
}

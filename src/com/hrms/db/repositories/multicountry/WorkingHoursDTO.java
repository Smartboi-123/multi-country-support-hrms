package com.hrms.db.repositories.multicountry;

/** DTO for working hours configuration per country */
public class WorkingHoursDTO {
    private String countryCode;
    private int hoursPerDay;
    private int daysPerWeek;

    public WorkingHoursDTO() {}

    public WorkingHoursDTO(String countryCode, int hoursPerDay, int daysPerWeek) {
        this.countryCode = countryCode;
        this.hoursPerDay = hoursPerDay;
        this.daysPerWeek = daysPerWeek;
    }

    public String getCountryCode()         { return countryCode; }
    public void setCountryCode(String v)   { this.countryCode = v; }

    public int getHoursPerDay()            { return hoursPerDay; }
    public void setHoursPerDay(int v)      { this.hoursPerDay = v; }

    public int getDaysPerWeek()            { return daysPerWeek; }
    public void setDaysPerWeek(int v)      { this.daysPerWeek = v; }

    @Override
    public String toString() {
        return "[WorkingHours] " + countryCode + " | " + hoursPerDay + "h/day, " + daysPerWeek + " days/week";
    }
}

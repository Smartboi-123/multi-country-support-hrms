package com.hrms.db.repositories.multicountry;

import java.util.List;

/** DTO for regional calendar (holidays, date format) */
public class CalendarDTO {
    private String       countryCode;
    private String       calendarType;  // e.g. Gregorian, Hijri
    private List<String> holidays;      // list of holiday dates as strings

    public CalendarDTO() {}

    public CalendarDTO(String countryCode, String calendarType, List<String> holidays) {
        this.countryCode  = countryCode;
        this.calendarType = calendarType;
        this.holidays     = holidays;
    }

    public String getCountryCode()              { return countryCode; }
    public void setCountryCode(String v)        { this.countryCode = v; }

    public String getCalendarType()             { return calendarType; }
    public void setCalendarType(String v)       { this.calendarType = v; }

    public List<String> getHolidays()           { return holidays; }
    public void setHolidays(List<String> v)     { this.holidays = v; }

    @Override
    public String toString() {
        return "[Calendar] " + countryCode + " | " + calendarType + " | Holidays: " + holidays.size();
    }
}

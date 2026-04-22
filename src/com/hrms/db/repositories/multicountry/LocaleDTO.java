package com.hrms.db.repositories.multicountry;

/** DTO for locale/region settings */
public class LocaleDTO {
    private String localeCode;   // e.g. en_IN, fr_FR
    private String language;
    private String timezone;
    private String dateFormat;

    public LocaleDTO() {}

    public LocaleDTO(String localeCode, String language, String timezone, String dateFormat) {
        this.localeCode  = localeCode;
        this.language    = language;
        this.timezone    = timezone;
        this.dateFormat  = dateFormat;
    }

    public String getLocaleCode()           { return localeCode; }
    public void setLocaleCode(String v)     { this.localeCode = v; }

    public String getLanguage()             { return language; }
    public void setLanguage(String v)       { this.language = v; }

    public String getTimezone()             { return timezone; }
    public void setTimezone(String v)       { this.timezone = v; }

    public String getDateFormat()           { return dateFormat; }
    public void setDateFormat(String v)     { this.dateFormat = v; }

    @Override
    public String toString() {
        return "[Locale] " + localeCode + " | " + language + " | TZ: " + timezone;
    }
}

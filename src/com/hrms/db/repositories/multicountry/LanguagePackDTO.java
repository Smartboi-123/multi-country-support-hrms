package com.hrms.db.repositories.multicountry;

/** DTO for a supported language pack */
public class LanguagePackDTO {
    private String languageCode;  // e.g. "en", "fr", "hi"
    private String languageName;
    private boolean isDefault;

    public LanguagePackDTO() {}

    public LanguagePackDTO(String languageCode, String languageName, boolean isDefault) {
        this.languageCode = languageCode;
        this.languageName = languageName;
        this.isDefault    = isDefault;
    }

    public String getLanguageCode()          { return languageCode; }
    public void setLanguageCode(String v)    { this.languageCode = v; }

    public String getLanguageName()          { return languageName; }
    public void setLanguageName(String v)    { this.languageName = v; }

    public boolean isDefault()               { return isDefault; }
    public void setDefault(boolean v)        { this.isDefault = v; }

    @Override
    public String toString() {
        return "[Language] " + languageCode + " | " + languageName + (isDefault ? " [DEFAULT]" : "");
    }
}

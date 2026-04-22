package com.hrms.db.repositories.multicountry;

/** DTO for generated reports (payroll, compliance, etc.) */
public class ReportDTO {
    private String reportID;
    private String reportType;
    private String content;
    private String generatedDate;

    public ReportDTO() {}

    public ReportDTO(String reportID, String reportType, String content, String generatedDate) {
        this.reportID      = reportID;
        this.reportType    = reportType;
        this.content       = content;
        this.generatedDate = generatedDate;
    }

    public String getReportID()             { return reportID; }
    public void setReportID(String v)       { this.reportID = v; }

    public String getReportType()           { return reportType; }
    public void setReportType(String v)     { this.reportType = v; }

    public String getContent()              { return content; }
    public void setContent(String v)        { this.content = v; }

    public String getGeneratedDate()        { return generatedDate; }
    public void setGeneratedDate(String v)  { this.generatedDate = v; }

    @Override
    public String toString() {
        return "[Report:" + reportType + "] " + reportID + " | " + generatedDate + "\n" + content;
    }
}

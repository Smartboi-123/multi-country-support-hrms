package com.hrms.db.repositories.multicountry;

/** DTO for workforce analytics metrics */
public class AnalyticsDTO {
    private String scope;            // "GLOBAL" or a country code
    private int    totalEmployees;
    private double avgSalary;
    private double turnoverRate;     // percentage

    public AnalyticsDTO() {}

    public AnalyticsDTO(String scope, int totalEmployees, double avgSalary, double turnoverRate) {
        this.scope          = scope;
        this.totalEmployees = totalEmployees;
        this.avgSalary      = avgSalary;
        this.turnoverRate   = turnoverRate;
    }

    public String getScope()                 { return scope; }
    public void setScope(String v)           { this.scope = v; }

    public int getTotalEmployees()           { return totalEmployees; }
    public void setTotalEmployees(int v)     { this.totalEmployees = v; }

    public double getAvgSalary()             { return avgSalary; }
    public void setAvgSalary(double v)       { this.avgSalary = v; }

    public double getTurnoverRate()          { return turnoverRate; }
    public void setTurnoverRate(double v)    { this.turnoverRate = v; }

    @Override
    public String toString() {
        return "[Analytics] " + scope + " | Employees: " + totalEmployees
                + " | AvgSalary: " + avgSalary + " | Turnover: " + turnoverRate + "%";
    }
}

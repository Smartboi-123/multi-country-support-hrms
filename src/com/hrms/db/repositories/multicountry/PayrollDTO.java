package com.hrms.db.repositories.multicountry;

/** DTO for employee payroll information */
public class PayrollDTO {
    private String employeeID;
    private String countryCode;
    private double baseSalary;
    private String currency;
    private String payrollPeriod;
    private double netPay;

    public PayrollDTO() {}

    public PayrollDTO(String employeeID, String countryCode, double baseSalary,
                      String currency, String payrollPeriod, double netPay) {
        this.employeeID    = employeeID;
        this.countryCode   = countryCode;
        this.baseSalary    = baseSalary;
        this.currency      = currency;
        this.payrollPeriod = payrollPeriod;
        this.netPay        = netPay;
    }

    public String getEmployeeID()           { return employeeID; }
    public void setEmployeeID(String v)     { this.employeeID = v; }

    public String getCountryCode()          { return countryCode; }
    public void setCountryCode(String v)    { this.countryCode = v; }

    public double getBaseSalary()           { return baseSalary; }
    public void setBaseSalary(double v)     { this.baseSalary = v; }

    public String getCurrency()             { return currency; }
    public void setCurrency(String v)       { this.currency = v; }

    public String getPayrollPeriod()        { return payrollPeriod; }
    public void setPayrollPeriod(String v)  { this.payrollPeriod = v; }

    public double getNetPay()               { return netPay; }
    public void setNetPay(double v)         { this.netPay = v; }

    @Override
    public String toString() {
        return "[Payroll] EMP:" + employeeID + " | " + currency + " " + netPay + " (" + payrollPeriod + ")";
    }
}

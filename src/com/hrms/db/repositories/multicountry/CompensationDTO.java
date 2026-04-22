package com.hrms.db.repositories.multicountry;

/** DTO for employee compensation details */
public class CompensationDTO {
    private String employeeID;
    private double baseSalary;
    private double bonus;
    private String currency;

    public CompensationDTO() {}

    public CompensationDTO(String employeeID, double baseSalary, double bonus, String currency) {
        this.employeeID = employeeID;
        this.baseSalary = baseSalary;
        this.bonus      = bonus;
        this.currency   = currency;
    }

    public String getEmployeeID()            { return employeeID; }
    public void setEmployeeID(String v)      { this.employeeID = v; }

    public double getBaseSalary()            { return baseSalary; }
    public void setBaseSalary(double v)      { this.baseSalary = v; }

    public double getBonus()                 { return bonus; }
    public void setBonus(double v)           { this.bonus = v; }

    public String getCurrency()              { return currency; }
    public void setCurrency(String v)        { this.currency = v; }

    @Override
    public String toString() {
        return "[Compensation] EMP:" + employeeID + " | Base: " + baseSalary
                + " | Bonus: " + bonus + " " + currency;
    }
}

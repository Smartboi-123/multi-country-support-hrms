package com.hrms.designpatterns.factory;

import com.hrms.db.repositories.multicountry.*;

// Define an interface
interface HRMSRecord
{
    void display();
}

// Implement concrete classes
class HRPolicyRecord implements HRMSRecord
{
    private final HRPolicyDTO dto;

    HRPolicyRecord(String countryCode, String policyName)
    {
        this.dto = new HRPolicyDTO(
            countryCode,
            policyName,
            "Auto-generated policy for " + countryCode,
            java.time.LocalDate.now().toString()
        );
    }

    public void display()
    {
        System.out.println("HR Policy — Country: " + dto.getCountryCode()
            + " | Policy: " + dto.getPolicyName());
    }

    public HRPolicyDTO getDTO() { return dto; }
}

class PayrollRecord implements HRMSRecord
{
    private final PayrollDTO dto;

    PayrollRecord(String employeeID, String countryCode, double baseSalary, String currency)
    {
        this.dto = new PayrollDTO(
            employeeID, countryCode, baseSalary, currency,
            java.time.YearMonth.now().toString(), baseSalary * 0.85
        );
    }

    public void display()
    {
        System.out.println("Payroll — Employee: " + dto.getEmployeeID()
            + " | Base: " + dto.getBaseSalary() + " " + dto.getCurrency());
    }

    public PayrollDTO getDTO() { return dto; }
}

class ComplianceRecord implements HRMSRecord
{
    private final ComplianceDTO dto;

    ComplianceRecord(String countryCode)
    {
        this.dto = new ComplianceDTO(
            countryCode,
            "Pending",
            java.time.LocalDate.now().toString(),
            "New compliance record — audit required"
        );
    }

    public void display()
    {
        System.out.println("Compliance — Country: " + dto.getCountryCode()
            + " | Status: " + dto.getStatus());
    }

    public ComplianceDTO getDTO() { return dto; }
}

class VisaRecord implements HRMSRecord
{
    private final VisaDTO dto;

    VisaRecord(String employeeID, String visaType, String expiryDate)
    {
        this.dto = new VisaDTO(employeeID, visaType, expiryDate, "Pending");
    }

    public void display()
    {
        System.out.println("Visa — Employee: " + dto.getEmployeeID()
            + " | Type: " + dto.getVisaType()
            + " | Expiry: " + dto.getExpiryDate());
    }

    public VisaDTO getDTO() { return dto; }
}

class MobilityRecord implements HRMSRecord
{
    private final MobilityDTO dto;

    MobilityRecord(String employeeID, String fromCountry, String toCountry)
    {
        this.dto = new MobilityDTO(employeeID, fromCountry, toCountry, "Initiated");
    }

    public void display()
    {
        System.out.println("Mobility — Employee: " + dto.getEmployeeID()
            + " | Transfer: " + dto.getFromCountry() + " → " + dto.getToCountry());
    }

    public MobilityDTO getDTO() { return dto; }
}

// Create factory class
class DTOFactory
{
    public HRMSRecord createRecord(String type, String countryCode)
    {
        if (type == null || type.isEmpty())
            return null;
        switch (type.toLowerCase())
        {
            case "hrpolicy":
                return new HRPolicyRecord(countryCode, "New Policy");
            case "payroll":
                return new PayrollRecord("EMP001", countryCode, 5000.0, "USD");
            case "compliance":
                return new ComplianceRecord(countryCode);
            case "visa":
                return new VisaRecord("EMP001", "Work", "2026-12-31");
            case "mobility":
                return new MobilityRecord("EMP001", countryCode, "US");
            default:
                throw new IllegalArgumentException("Unknown record type: " + type);
        }
    }
}

// Use it in client code
public class DTOFactoryExample
{
    public static void main(String[] args)
    {
        DTOFactory factory = new DTOFactory();

        HRMSRecord record = factory.createRecord("hrpolicy", "IN");
        record.display();

        record = factory.createRecord("compliance", "US");
        record.display();

        record = factory.createRecord("visa", "SG");
        record.display();

        record = factory.createRecord("mobility", "IN");
        record.display();
    }
}

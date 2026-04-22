package com.hrms.designpatterns.adapter;

// External Payroll API (Adaptee Interface — like AdvancedMediaPlayer)
interface ExternalPayrollAPI
{
    public void fetchSAPPayroll(String employeeID);
    public void fetchADPPayroll(String employeeID);
}

// Concrete classes implementing the above interface

class SAPSystem implements ExternalPayrollAPI
{
    @Override
    public void fetchSAPPayroll(String employeeID)
    {
        System.out.println("Fetching SAP payroll for employee: " + employeeID);
    }

    @Override
    public void fetchADPPayroll(String employeeID)
    {
        // do nothing
    }
}

class ADPSystem implements ExternalPayrollAPI
{
    @Override
    public void fetchSAPPayroll(String employeeID)
    {
        // do nothing
    }

    @Override
    public void fetchADPPayroll(String employeeID)
    {
        System.out.println("Fetching ADP payroll for employee: " + employeeID);
    }
}

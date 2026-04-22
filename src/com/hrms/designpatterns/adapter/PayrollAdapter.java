package com.hrms.designpatterns.adapter;

class PayrollAdapter implements IPayrollTarget
{
    ExternalPayrollAPI externalSystem;

    public PayrollAdapter(String system)
    {
        if (system.equalsIgnoreCase("sap"))
        {
            externalSystem = new SAPSystem();
        }
        else if (system.equalsIgnoreCase("adp"))
        {
            externalSystem = new ADPSystem();
        }
    }

    @Override
    public void process(String system, String employeeID)
    {
        if (system.equalsIgnoreCase("sap"))
        {
            externalSystem.fetchSAPPayroll(employeeID);
        }
        else if (system.equalsIgnoreCase("adp"))
        {
            externalSystem.fetchADPPayroll(employeeID);
        }
    }
}

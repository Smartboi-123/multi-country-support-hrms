package com.hrms.designpatterns.adapter;

class HRMSPayrollService implements IPayrollTarget
{
    PayrollAdapter payrollAdapter;

    @Override
    public void process(String system, String employeeID)
    {
        // inbuilt support for internal HRMS payroll
        if (system.equalsIgnoreCase("internal"))
        {
            System.out.println("Processing internal HRMS payroll for employee: " + employeeID);
        }

        // payrollAdapter provides support for external systems
        else if (system.equalsIgnoreCase("sap") || system.equalsIgnoreCase("adp"))
        {
            payrollAdapter = new PayrollAdapter(system);
            payrollAdapter.process(system, employeeID);
        }

        else
        {
            System.out.println("Invalid system. " + system + " format not supported");
        }
    }
}

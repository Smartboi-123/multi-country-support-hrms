package com.hrms.designpatterns.adapter;

public class PayrollAdapterDemo
{
    public static void main(String[] args)
    {
        HRMSPayrollService payrollService = new HRMSPayrollService();

        payrollService.process("internal", "EMP001");
        payrollService.process("sap",      "EMP002");
        payrollService.process("adp",      "EMP003");
        payrollService.process("workday",  "EMP004");
    }
}

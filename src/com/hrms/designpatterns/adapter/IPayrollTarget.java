package com.hrms.designpatterns.adapter;

// Payroll Processor (Target Interface — like MediaPlayer)
public interface IPayrollTarget
{
    public void process(String system, String employeeID);
}

package com.hrms.designpatterns.iterator;

import com.hrms.db.repositories.multicountry.PayrollDTO;

public class IteratorPatternDemo
{
    public static void main(String[] args)
    {
        // Build a repository of mixed-country payroll records
        PayrollRepository repository = new PayrollRepository("IN");

        repository.addRecord(new PayrollDTO("EMP001", "IN", 60000, "INR", "2025-01", 51000));
        repository.addRecord(new PayrollDTO("EMP002", "US", 90000, "USD", "2025-01", 76500));
        repository.addRecord(new PayrollDTO("EMP003", "IN", 75000, "INR", "2025-01", 63750));
        repository.addRecord(new PayrollDTO("EMP004", "SG", 85000, "SGD", "2025-01", 72250));
        repository.addRecord(new PayrollDTO("EMP005", "IN", 50000, "INR", "2025-01", 42500));

        // Iterate — only IN records are returned, others are skipped
        System.out.println("Payroll records for country: IN");
        System.out.println("--------------------------------");

        Iterator iterator = repository.createIterator();

        while (iterator.hasNext())
        {
            PayrollDTO record = (PayrollDTO) iterator.next();
            System.out.println("Employee: " + record.getEmployeeID()
                + " | Base: " + record.getBaseSalary() + " " + record.getCurrency()
                + " | Net: "  + record.getNetPay());
        }
    }
}

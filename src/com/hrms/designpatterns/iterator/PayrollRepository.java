package com.hrms.designpatterns.iterator;

import com.hrms.db.repositories.multicountry.PayrollDTO;
import java.util.ArrayList;
import java.util.List;

// Concrete Collection — holds all payroll records and creates country-specific iterators
class PayrollRepository implements PayrollCollection
{
    private List<PayrollDTO> records = new ArrayList<>();
    private String countryCode;

    public PayrollRepository(String countryCode)
    {
        this.countryCode = countryCode;
    }

    public void addRecord(PayrollDTO record)
    {
        records.add(record);
    }

    @Override
    public Iterator createIterator()
    {
        return new CountryPayrollIterator(records, countryCode);
    }
}

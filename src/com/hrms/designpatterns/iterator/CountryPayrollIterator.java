package com.hrms.designpatterns.iterator;

import com.hrms.db.repositories.multicountry.PayrollDTO;
import java.util.List;

// Concrete Iterator — walks through payroll records for a specific country
class CountryPayrollIterator implements Iterator
{
    private List<PayrollDTO> payrollList;
    private String countryCode;
    private int index;

    public CountryPayrollIterator(List<PayrollDTO> payrollList, String countryCode)
    {
        this.payrollList = payrollList;
        this.countryCode = countryCode;
        this.index       = 0;
        advanceToNext();
    }

    @Override
    public boolean hasNext()
    {
        return index < payrollList.size();
    }

    @Override
    public Object next()
    {
        PayrollDTO record = payrollList.get(index);
        index++;
        advanceToNext();
        return record;
    }

    // Skip ahead to the next record matching the country filter
    private void advanceToNext()
    {
        while (index < payrollList.size() &&
               !payrollList.get(index).getCountryCode().equalsIgnoreCase(countryCode))
        {
            index++;
        }
    }
}

package com.hrms.designpatterns.observer;

// OBSERVER PATTERN — Step 4: Running it all together
// ComplianceManager is the SUBJECT. HRSystem and FinanceSystem are OBSERVERS.
// When ComplianceManager fires an event, both observers are notified automatically.
public class ObserverPatternDemo
{
    public static void main(String[] args)
    {
        // Create the subject
        ComplianceManager manager = new ComplianceManager();

        // Register observers (listeners)
        manager.addObserver(new HRSystem());
        manager.addObserver(new FinanceSystem());

        System.out.println();

        // Fire events — both observers react automatically
        manager.notifyComplianceUpdate("IN", "Non-Compliant");
        System.out.println();

        manager.notifyExchangeRateChange("USD", "INR", 84.5);
        System.out.println();

        manager.notifyLegalUpdate("US");
    }
}

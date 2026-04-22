package com.hrms.designpatterns.observer;

// OBSERVER PATTERN — Step 3b: A Concrete Observer (Finance department reacts to events)
public class FinanceSystem implements ComplianceObserver
{
    @Override
    public void onEvent(String countryCode, String eventType, String message)
    {
        switch (eventType)
        {
            case "RATE_CHANGE":
                System.out.println("[FinanceSystem] Exchange rate changed"
                    + " — recalculating multi-currency payroll budgets.");
                break;
            case "COMPLIANCE_UPDATE":
                System.out.println("[FinanceSystem] Compliance update for " + countryCode
                    + " — adjusting tax provisions.");
                break;
            case "LEGAL_UPDATE":
                System.out.println("[FinanceSystem] Legal update for " + countryCode
                    + " — updating statutory payment schedules.");
                break;
            default:
                System.out.println("[FinanceSystem] Event: " + eventType + " | " + message);
        }
    }
}

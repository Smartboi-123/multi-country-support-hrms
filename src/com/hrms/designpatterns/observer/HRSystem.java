package com.hrms.designpatterns.observer;

// OBSERVER PATTERN — Step 3a: A Concrete Observer (HR department reacts to events)
public class HRSystem implements ComplianceObserver
{
    @Override
    public void onEvent(String countryCode, String eventType, String message)
    {
        switch (eventType)
        {
            case "COMPLIANCE_UPDATE":
                System.out.println("[HRSystem] Compliance alert for " + countryCode
                    + " — reviewing HR policies.");
                break;
            case "LEGAL_UPDATE":
                System.out.println("[HRSystem] Legal update for " + countryCode
                    + " — updating employee contracts.");
                break;
            case "RATE_CHANGE":
                System.out.println("[HRSystem] Exchange rate changed"
                    + " — flagging expat salary reviews.");
                break;
            default:
                System.out.println("[HRSystem] Event: " + eventType + " | " + message);
        }
    }
}

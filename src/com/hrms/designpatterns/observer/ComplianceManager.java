package com.hrms.designpatterns.observer;

import java.util.ArrayList;
import java.util.List;

// OBSERVER PATTERN — Step 2: The Subject (the one who sends notifications)
// ComplianceManager keeps a list of observers and alerts them when things change.
public class ComplianceManager
{
    // All registered listeners are stored here
    private final List<ComplianceObserver> observers = new ArrayList<>();

    // Add a listener
    public void addObserver(ComplianceObserver observer)
    {
        observers.add(observer);
        System.out.println("[ComplianceManager] Registered: " + observer.getClass().getSimpleName());
    }

    // Remove a listener
    public void removeObserver(ComplianceObserver observer)
    {
        observers.remove(observer);
    }

    // Call this when a country's compliance status changes
    public void notifyComplianceUpdate(String countryCode, String newStatus)
    {
        notifyAll("COMPLIANCE_UPDATE", countryCode,
            "Compliance for " + countryCode + " changed to: " + newStatus);
    }

    // Call this when an exchange rate changes
    public void notifyExchangeRateChange(String from, String to, double newRate)
    {
        notifyAll("RATE_CHANGE", "GLOBAL",
            "Rate " + from + "→" + to + " is now: " + newRate);
    }

    // Call this when legal regulations are updated
    public void notifyLegalUpdate(String countryCode)
    {
        notifyAll("LEGAL_UPDATE", countryCode,
            "Legal regulations updated for: " + countryCode);
    }

    // Internal: sends the event to every registered observer
    private void notifyAll(String eventType, String countryCode, String message)
    {
        for (ComplianceObserver observer : observers)
        {
            observer.onEvent(countryCode, eventType, message);
        }
    }
}

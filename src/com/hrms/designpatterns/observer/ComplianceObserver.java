package com.hrms.designpatterns.observer;

// OBSERVER PATTERN — Step 1: The Observer Interface
// Any class that wants to LISTEN for compliance events must implement this.
public interface ComplianceObserver
{
    void onEvent(String countryCode, String eventType, String message);
}

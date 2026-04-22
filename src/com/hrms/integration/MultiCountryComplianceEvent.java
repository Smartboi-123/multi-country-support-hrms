package com.hrms.integration;

import com.benefits.events.BenefitsEvent;

/**
 * Custom BenefitsEvent that carries a MultiCountry compliance or rate-change
 * event into the Benefits_Administration event bus.
 *
 * WHY: Our ComplianceManager fires events (compliance updates, rate changes).
 *      The Benefits subsystem listens on BenefitsEventPublisher. This class
 *      wraps our event data in a BenefitsEvent so it can travel on their bus
 *      and be handled by AuditEventListener and NotificationEventListener.
 */
public class MultiCountryComplianceEvent extends BenefitsEvent {

    private final String eventType;     // e.g. COMPLIANCE_UPDATE, RATE_CHANGE
    private final String countryCode;
    private final String message;

    public MultiCountryComplianceEvent(String employeeId, String performedBy,
                                       String eventType, String countryCode,
                                       String message) {
        super(employeeId, performedBy);
        this.eventType   = eventType;
        this.countryCode = countryCode;
        this.message     = message;
    }

    @Override
    public String getEventDescription() {
        return "[MultiCountry:" + eventType + "] Country=" + countryCode + " | " + message;
    }

    public String getEventType()   { return eventType; }
    public String getCountryCode() { return countryCode; }
    public String getMessage()     { return message; }
}

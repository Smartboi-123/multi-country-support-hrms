package com.hrms.integration;

import com.benefits.events.BenefitsEvent;
import com.benefits.events.BenefitsEventListener;
import com.benefits.events.BenefitsEventPublisher;
import com.hrms.designpatterns.observer.ComplianceObserver;

/**
 * ═══════════════════════════════════════════════════════════════
 * OBSERVER BRIDGE — BenefitsEventBridge
 * ═══════════════════════════════════════════════════════════════
 *
 * This class bridges TWO observer systems:
 *
 * Direction 1 (MultiCountry → Benefits):
 *   Implements our ComplianceObserver.
 *   When our ComplianceManager fires (compliance update, rate change),
 *   this bridge forwards it to BenefitsEventPublisher so that
 *   AuditEventListener and NotificationEventListener in the Benefits
 *   subsystem are also notified.
 *
 * Direction 2 (Benefits → MultiCountry):
 *   Implements BenefitsEventListener.
 *   When the Benefits subsystem fires enrollment/claim events,
 *   this bridge receives them and logs them in the MultiCountry context
 *   (useful for cross-system audit trail).
 *
 * WHY: Without this bridge, the two systems are completely isolated.
 *      Compliance changes in MultiCountry would not trigger Benefit
 *      audit logs. Enrollment approvals would not surface in MultiCountry.
 * ═══════════════════════════════════════════════════════════════
 */
public class BenefitsEventBridge implements ComplianceObserver, BenefitsEventListener {

    // The Benefits subsystem's event bus — we publish to it
    private final BenefitsEventPublisher benefitsEventPublisher;

    public BenefitsEventBridge(BenefitsEventPublisher benefitsEventPublisher) {
        this.benefitsEventPublisher = benefitsEventPublisher;
        // Register ourselves to also RECEIVE events from the Benefits bus
        benefitsEventPublisher.subscribe(this);
        System.out.println("[BenefitsEventBridge] Registered as observer on both systems.");
    }

    // ── Direction 1: Our ComplianceManager → Benefits event bus ──────────

    /**
     * Called by our ComplianceManager when a compliance or rate event fires.
     * Wraps it in a MultiCountryComplianceEvent and publishes to Benefits bus.
     */
    @Override
    public void onEvent(String countryCode, String eventType, String message) {
        System.out.println("[BenefitsEventBridge] Forwarding MultiCountry event to Benefits bus: "
            + eventType + " | " + countryCode);

        // Wrap our event into a BenefitsEvent and publish to their bus
        MultiCountryComplianceEvent event = new MultiCountryComplianceEvent(
            "SYSTEM",        // employeeId (system-level event)
            "MultiCountryService",  // performedBy
            eventType,
            countryCode,
            message
        );
        benefitsEventPublisher.publish(event);
    }

    // ── Direction 2: Benefits event bus → our system ─────────────────────

    /**
     * Called by the Benefits subsystem's BenefitsEventPublisher when it publishes
     * an event (enrollment approved, claim filed, payroll updated, etc.).
     * We surface this in MultiCountry's console/log for cross-system visibility.
     */
    @Override
    public void onEvent(BenefitsEvent event) {
        System.out.println("[BenefitsEventBridge] Received from Benefits bus → "
            + event.getEventDescription()
            + " | Employee: " + event.getEmployeeId()
            + " | At: " + event.getOccurredAt());
        // In a real system: update MultiCountry audit log, trigger compliance re-check, etc.
    }
}

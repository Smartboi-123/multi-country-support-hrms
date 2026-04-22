package com.hrms;

import com.hrms.ui.HRMSMainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main — Entry point for the Multi-Country HRMS application.
 *
 * Architecture summary:
 * ┌─────────────┐
 * │  Swing UI   │  HRMSMainFrame (8 tabs)
 * └──────┬──────┘
 *        │ calls
 * ┌──────▼──────┐
 * │   Service   │  MultiCountryService (business logic)
 * └──────┬──────┘
 *    ┌───┼───────────────────────────────┐
 *    │   │                               │
 * ┌──▼───▼──┐  ┌─────────────┐  ┌───────▼───────┐
 * │  Repo   │  │  Factory    │  │    Observer   │
 * │  Impl   │  │  (Creat.)   │  │  (Behavioral) │
 * └─────────┘  └─────────────┘  └───────────────┘
 *                     ▲
 *              ┌──────┘
 *         ┌────▼────┐
 *         │ Adapter │  wraps ExternalPayrollSystem
 *         └─────────┘
 *
 * Design Patterns:
 *   Factory  → DTOFactory          (centralised DTO creation)
 *   Adapter  → PayrollAdapter      (wraps ExternalPayrollSystem)
 *   Observer → ComplianceManager   (notifies HRSystem + FinanceSystem)
 */
public class Main {

    public static void main(String[] args) {
        // Use system look-and-feel for native appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Launch Swing UI on the Event Dispatch Thread (Swing threading rule)
        SwingUtilities.invokeLater(() -> {
            HRMSMainFrame frame = new HRMSMainFrame();
            frame.setVisible(true);
        });
    }
}

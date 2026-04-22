package com.hrms;

import com.benefits.audit.dao.AuditLogDAOImpl;
import com.benefits.audit.service.AuditServiceImpl;
import com.benefits.catalog.dao.BenefitPlanDAOImpl;
import com.benefits.catalog.facade.BenefitsCatalogFacade;
import com.benefits.catalog.factory.BenefitPlanFactoryImpl;
import com.benefits.eligibility.service.EligibilityServiceImpl;
import com.benefits.eligibility.strategy.EmploymentTypeEligibilityStrategy;
import com.benefits.eligibility.strategy.SalaryBandEligibilityStrategy;
import com.benefits.eligibility.strategy.WaitingPeriodEligibilityStrategy;
import com.benefits.enrollment.dao.EnrollmentDAOImpl;
import com.benefits.enrollment.facade.EnrollmentFacade;
import com.benefits.enrollment.service.EnrollmentServiceImpl;
import com.benefits.events.AuditEventListener;
import com.benefits.events.BenefitsEventPublisher;
import com.benefits.events.NotificationEventListener;
import com.benefits.facade.BenefitsProfileFacade;
import com.benefits.notification.dao.NotificationDAOImpl;
import com.benefits.notification.service.NotificationServiceImpl;

import com.hrms.integration.BenefitsEventBridge;
import com.hrms.integration.BenefitsSubsystemBridge;
import com.hrms.integration.HRMSDatabaseBridge;
import com.hrms.service.MultiCountryService;
import com.hrms.ui.HRMSMainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * IntegratedMain — boots the fully integrated HRMS system.
 *
 * Three codebases, one shared database:
 *
 *   ┌─────────────────────────────────────────────────────────────┐
 *   │              SHARED DATABASE (hibernate.cfg.xml)            │
 *   │         hrms-database-1.0-SNAPSHOT.jar                      │
 *   │   RepositoryFactory → all subsystem DAOs + entities         │
 *   └──────────┬──────────────────────┬──────────────────┬────────┘
 *              │                      │                  │
 *   ┌──────────▼──────────┐  ┌────────▼───────┐  ┌──────▼──────────────┐
 *   │  MultiCountry HRMS  │  │    Benefits    │  │  Other subsystems   │
 *   │  (com.hrms.*)       │  │ (com.benefits) │  │  Payroll, Leave,    │
 *   │  OUR TEAM'S MODULE  │  │  PooravBolar   │  │  Recruitment, etc.  │
 *   └─────────────────────┘  └────────────────┘  └─────────────────────┘
 *
 * Boot sequence:
 *  1.  HRMSDatabaseBridge   — initialise Hibernate + get all shared DAOs
 *  2.  BenefitsEventPublisher — shared event bus; register Audit + Notification listeners
 *  3.  BenefitsCatalogFacade  — Benefits catalog (Factory Pattern)
 *  4.  EligibilityServiceImpl — runs strategies (Strategy Pattern)
 *  5.  EnrollmentFacade       — enrollment pipeline
 *  6.  BenefitsProfileFacade  — employee profile management
 *  7.  BenefitsSubsystemBridge — wraps all Benefits facades for MultiCountry
 *  8.  MultiCountryService    — receives both DB bridge and Benefits bridge
 *  9.  BenefitsEventBridge    — connects our ComplianceManager → Benefits event bus
 * 10.  HRMSMainFrame          — launch Swing UI
 */
public class IntegratedMain {

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   Multi-Country HRMS  ×  Benefits Administration     ║");
        System.out.println("║   Shared Database: hrms-database-1.0-SNAPSHOT.jar    ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        // ── Step 1: Connect to the shared HRMS database ───────────────
        System.out.println("[Boot] Step 1 — Connecting to shared HRMS database...");
        HRMSDatabaseBridge dbBridge = new HRMSDatabaseBridge();
        if (!dbBridge.isHealthy()) {
            System.out.println("[Boot] WARNING: DB connection check failed. Data will not persist.");
        }

        // ── Step 2: Benefits event bus + listeners ────────────────────
        // Note: Benefits_Administration's DAOs (AuditLogDAOImpl, NotificationDAOImpl)
        //       also write to the SAME shared database through hibernate.cfg.xml.
        System.out.println("[Boot] Step 2 — Wiring Benefits event bus (Observer Pattern)...");
        BenefitsEventPublisher eventPublisher = new BenefitsEventPublisher();
        eventPublisher.subscribe(new AuditEventListener(
            new AuditServiceImpl(new AuditLogDAOImpl())));
        eventPublisher.subscribe(new NotificationEventListener(
            new NotificationServiceImpl(new NotificationDAOImpl())));

        // ── Step 3: Benefits catalog facade ──────────────────────────
        System.out.println("[Boot] Step 3 — BenefitsCatalogFacade (Factory Pattern)...");
        BenefitsCatalogFacade catalogFacade = new BenefitsCatalogFacade(
            new BenefitPlanDAOImpl(), new BenefitPlanFactoryImpl());

        // ── Step 4: Benefits profile facade ──────────────────────────
        System.out.println("[Boot] Step 4 — BenefitsProfileFacade...");
        BenefitsProfileFacade profileFacade = new BenefitsProfileFacade();

        // ── Step 5: Eligibility strategies (Strategy Pattern) ─────────
        System.out.println("[Boot] Step 5 — EligibilityServiceImpl (Strategy Pattern)...");
        EligibilityServiceImpl eligibilityService = new EligibilityServiceImpl(
            profileFacade, catalogFacade,
            new EmploymentTypeEligibilityStrategy(),
            new SalaryBandEligibilityStrategy(),
            new WaitingPeriodEligibilityStrategy()
        );

        // ── Step 6: Enrollment facade ─────────────────────────────────
        System.out.println("[Boot] Step 6 — EnrollmentFacade...");
        EnrollmentFacade enrollmentFacade = new EnrollmentFacade(
            new EnrollmentServiceImpl(
                new EnrollmentDAOImpl(), eligibilityService, eventPublisher),
            eligibilityService,
            eventPublisher
        );

        // ── Step 7: Benefits subsystem bridge ─────────────────────────
        System.out.println("[Boot] Step 7 — BenefitsSubsystemBridge...");
        BenefitsSubsystemBridge benefitsBridge = new BenefitsSubsystemBridge(
            catalogFacade, enrollmentFacade, profileFacade);

        // ── Step 8: MultiCountryService (receives both bridges) ───────
        System.out.println("[Boot] Step 8 — MultiCountryService...");
        MultiCountryService service = new MultiCountryService(benefitsBridge);
        // Inject the shared DB bridge — service now reads/writes the real database
        service.setDatabaseBridge(dbBridge);

        // ── Step 9: Cross-system observer bridge ──────────────────────
        // BenefitsEventBridge: ComplianceManager events → Benefits event bus
        // So compliance updates and rate changes are also audited + notified
        // through the Benefits_Administration's AuditService + NotificationService.
        System.out.println("[Boot] Step 9 — Wiring cross-system observer bridge...");
        BenefitsEventBridge eventBridge = new BenefitsEventBridge(eventPublisher);
        service.registerBenefitsEventBridge(eventBridge);

        System.out.println("\n[Boot] ✓ All systems integrated. Shared DB active. Launching UI...\n");

        // ── Step 10: Launch Swing UI ──────────────────────────────────
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        MultiCountryService finalService = service;
        HRMSDatabaseBridge  finalDB      = dbBridge;

        SwingUtilities.invokeLater(() -> {
            HRMSMainFrame frame = new HRMSMainFrame(finalService);
            frame.setVisible(true);
            // Shutdown hook — close DB cleanly on window close
            Runtime.getRuntime().addShutdownHook(new Thread(finalDB::shutdown));
        });
    }
}

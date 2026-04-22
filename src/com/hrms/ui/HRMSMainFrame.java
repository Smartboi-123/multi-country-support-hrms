package com.hrms.ui;

import com.hrms.db.repositories.multicountry.*;
import com.hrms.service.MultiCountryService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

/**
 * HRMSMainFrame — Swing GUI for the Multi-Country HRMS subsystem.
 *
 * Uses JTabbedPane for 4 main sections:
 *   1. HR Policy
 *   2. Payroll & Currency
 *   3. Localization
 *   4. Compliance
 *
 * All button actions delegate to MultiCountryService (service layer).
 */
public class HRMSMainFrame extends JFrame {

    private final MultiCountryService service;

    // Shared country selector used across tabs
    private final JComboBox<String> globalCountrySelector;
    private static final String[] COUNTRIES = {"IN", "US", "DE", "JP", "GB", "AU"};

    /** Standalone constructor — uses in-memory service, no Benefits bridge */
    public HRMSMainFrame() {
        this(new MultiCountryService());
    }

    /** Integrated constructor — accepts a pre-wired service (with Benefits bridge) */
    public HRMSMainFrame(MultiCountryService service) {
        this.service = service;
        this.globalCountrySelector = new JComboBox<>(COUNTRIES);
        setTitle("Multi-Country HRMS — Integrated Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        // ── Top bar ────────────────────────────────────────────────
        add(buildTopBar(), BorderLayout.NORTH);

        // ── Tabbed content area ────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("HR Policy",         buildHRPolicyTab());
        tabs.addTab("Payroll & Currency", buildPayrollTab());
        tabs.addTab("Localization",       buildLocalizationTab());
        tabs.addTab("Compliance",         buildComplianceTab());
        tabs.addTab("Analytics",          buildAnalyticsTab());
        tabs.addTab("Benefits",           buildBenefitsTab());
        tabs.addTab("Mobility",           buildMobilityTab());
        tabs.addTab("Admin Control",      buildAdminTab());
        tabs.addTab("⚡ Benefits Integration", buildIntegrationTab());

        add(tabs, BorderLayout.CENTER);

        // ── Status bar ─────────────────────────────────────────────
        JLabel statusBar = new JLabel("  Ready — Select a country and use the tabs.");
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        add(statusBar, BorderLayout.SOUTH);
    }

    // ══════════════════════════════════════════════════════════════════
    // TOP BAR
    // ══════════════════════════════════════════════════════════════════

    private JPanel buildTopBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBackground(new Color(30, 90, 160));

        JLabel title = new JLabel("🌍  Multi-Country HRMS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel countryLabel = new JLabel("  Active Country:");
        countryLabel.setForeground(Color.WHITE);

        panel.add(title);
        panel.add(countryLabel);
        panel.add(globalCountrySelector);
        return panel;
    }

    // ══════════════════════════════════════════════════════════════════
    // TAB 1: HR POLICY
    // ══════════════════════════════════════════════════════════════════

    private JPanel buildHRPolicyTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Output area
        JTextArea output = new JTextArea(10, 50);
        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 12));

        // Form panel
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(new TitledBorder("HR Policy Operations"));

        JTextField policyNameField = new JTextField("New Leave Policy");

        // Button: Get Policy
        JButton getBtn = new JButton("Get HR Policy");
        getBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            HRPolicyDTO p = service.getHRPolicy(country);
            output.setText("=== HR Policy for " + country + " ===\n" + p.toString()
                + "\n\nPolicy Name: " + p.getPolicyName()
                + "\nDescription: " + p.getDescription()
                + "\nEffective: " + p.getEffectiveDate());
        });

        // Button: Create Policy (uses Factory Pattern internally in service)
        JButton createBtn = new JButton("Create HR Policy");
        createBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            String name = policyNameField.getText().trim();
            if (name.isEmpty()) { showError("Policy name cannot be empty."); return; }
            service.createHRPolicy(country, name);
            output.setText("[Factory Pattern used]\nHR Policy created for: " + country
                + "\nPolicy: " + name + "\n(Factory auto-set description & date)");
        });

        // Button: Get Employment Types
        JButton empTypesBtn = new JButton("Get Employment Types");
        empTypesBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            List<EmploymentTypeDTO> types = service.getEmploymentTypes(country);
            StringBuilder sb = new StringBuilder("Employment Types for " + country + ":\n");
            types.forEach(t -> sb.append("  • ").append(t).append("\n"));
            output.setText(sb.toString());
        });

        form.add(new JLabel("Policy Name:"));
        form.add(policyNameField);
        form.add(getBtn);
        form.add(createBtn);
        form.add(empTypesBtn);
        form.add(new JLabel(""));

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════════════
    // TAB 2: PAYROLL & CURRENCY
    // ══════════════════════════════════════════════════════════════════

    private JPanel buildPayrollTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea output = new JTextArea(10, 50);
        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(new TitledBorder("Payroll & Currency Operations"));

        JTextField empIDField    = new JTextField("E001");
        JTextField fromCurrField = new JTextField("USD");
        JTextField toCurrField   = new JTextField("INR");
        JTextField rateField     = new JTextField("84.0");
        JTextField periodField   = new JTextField("2025-05");

        // Get Payroll
        JButton getPayrollBtn = new JButton("Get Payroll Details");
        getPayrollBtn.addActionListener(e -> {
            String empID   = empIDField.getText().trim();
            String country = (String) globalCountrySelector.getSelectedItem();
            PayrollDTO p = service.getPayrollDetails(empID, country);
            output.setText("=== Payroll ===\n" + p.toString()
                + "\nBase: " + p.getCurrency() + " " + p.getBaseSalary()
                + "\nNet Pay: " + p.getCurrency() + " " + p.getNetPay()
                + "\nPeriod: " + p.getPayrollPeriod());
        });

        // External Payroll via Adapter
        JButton extPayrollBtn = new JButton("Fetch via External System");
        extPayrollBtn.addActionListener(e -> {
            String empID   = empIDField.getText().trim();
            String country = (String) globalCountrySelector.getSelectedItem();
            PayrollDTO p = service.getPayrollFromExternalSystem(empID, country);
            output.setText("[Adapter Pattern used]\nFetched from ExternalPayrollSystem:\n"
                + p.toString() + "\nRaw CSV parsed → PayrollDTO");
        });

        // Get Exchange Rate
        JButton rateBtn = new JButton("Get Exchange Rate");
        rateBtn.addActionListener(e -> {
            String from = fromCurrField.getText().trim().toUpperCase();
            String to   = toCurrField.getText().trim().toUpperCase();
            ExchangeRateDTO r = service.getExchangeRate(from, to);
            output.setText("Exchange Rate: " + r.toString());
        });

        // Update Rate (triggers Observer)
        JButton updateRateBtn = new JButton("Update Rate (fires Observer)");
        updateRateBtn.addActionListener(e -> {
            try {
                String from = fromCurrField.getText().trim().toUpperCase();
                String to   = toCurrField.getText().trim().toUpperCase();
                double rate = Double.parseDouble(rateField.getText().trim());
                service.updateExchangeRate(from, to, rate);
                output.setText("[Observer Pattern fired]\nRate updated: " + from + "→" + to + " = " + rate
                    + "\n\nObservers notified:\n  → HRSystem: flagging expat salary reviews\n"
                    + "  → FinanceSystem: recalculating payroll budgets\n\n(See console for details)");
            } catch (NumberFormatException ex) {
                showError("Invalid rate value.");
            }
        });

        // Process Payroll
        JButton processBtn = new JButton("Process Payroll");
        processBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            String period  = periodField.getText().trim();
            service.processPayroll(country, period);
            output.setText("Payroll processed for " + country + " | Period: " + period);
        });

        // Global Report — shown in JTable
        JButton reportBtn = new JButton("Global Payroll Report");
        reportBtn.addActionListener(e -> {
            ReportDTO r = service.generateGlobalPayrollReport();
            output.setText("=== " + r.getReportType() + " ===\n"
                + "Report ID: " + r.getReportID() + "\nDate: " + r.getGeneratedDate()
                + "\n\n" + r.getContent());
        });

        // Tax Rules
        JButton taxBtn = new JButton("Get Tax Rules");
        taxBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            TaxRegimeDTO t = service.getTaxRules(country);
            output.setText("Tax Rules for " + country + ":\n" + t.toString()
                + "\nRate: " + t.getTaxRate() + "% | Type: " + t.getRegimeType());
        });

        form.add(new JLabel("Employee ID:")); form.add(empIDField);
        form.add(new JLabel("From Currency:")); form.add(fromCurrField);
        form.add(new JLabel("To Currency:")); form.add(toCurrField);
        form.add(new JLabel("New Rate:")); form.add(rateField);
        form.add(new JLabel("Payroll Period:")); form.add(periodField);
        form.add(getPayrollBtn);    form.add(extPayrollBtn);
        form.add(rateBtn);          form.add(updateRateBtn);
        form.add(processBtn);       form.add(reportBtn);
        form.add(taxBtn);           form.add(new JLabel(""));

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════════════
    // TAB 3: LOCALIZATION
    // ══════════════════════════════════════════════════════════════════

    private JPanel buildLocalizationTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea output = new JTextArea(10, 50);
        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(new TitledBorder("Localization Operations"));

        JTextField localeField = new JTextField("en_IN");
        JTextField empLangField = new JTextField("E001");
        JTextField langCodeField = new JTextField("hi");

        JButton getLocaleBtn = new JButton("Get Locale");
        getLocaleBtn.addActionListener(e -> {
            LocaleDTO loc = service.getLocale(localeField.getText().trim());
            output.setText("=== Locale ===\n" + loc.toString()
                + "\nLanguage: " + loc.getLanguage()
                + "\nTimezone: " + loc.getTimezone()
                + "\nDate Format: " + loc.getDateFormat());
        });

        JButton getLangsBtn = new JButton("Supported Languages");
        getLangsBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            List<LanguagePackDTO> langs = service.getSupportedLanguages(country);
            StringBuilder sb = new StringBuilder("Languages for " + country + ":\n");
            langs.forEach(l -> sb.append("  • ").append(l).append("\n"));
            output.setText(sb.toString());
        });

        JButton setLangBtn = new JButton("Set Employee Language");
        setLangBtn.addActionListener(e -> {
            String empID = empLangField.getText().trim();
            String lang  = langCodeField.getText().trim();
            service.setUserLanguage(empID, lang);
            output.setText("Language '" + lang + "' set for employee: " + empID);
        });

        JButton calendarBtn = new JButton("Get Regional Calendar");
        calendarBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            CalendarDTO cal = service.getRegionalCalendar(country);
            output.setText("=== Calendar for " + country + " ===\n"
                + "Type: " + cal.getCalendarType()
                + "\nHolidays:\n");
            cal.getHolidays().forEach(h -> output.append("  • " + h + "\n"));
        });

        form.add(new JLabel("Locale Code:")); form.add(localeField);
        form.add(new JLabel("Employee ID:")); form.add(empLangField);
        form.add(new JLabel("Language Code:")); form.add(langCodeField);
        form.add(getLocaleBtn);   form.add(getLangsBtn);
        form.add(setLangBtn);     form.add(calendarBtn);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════════════
    // TAB 4: COMPLIANCE
    // ══════════════════════════════════════════════════════════════════

    private JPanel buildComplianceTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea output = new JTextArea(10, 50);
        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(new TitledBorder("Compliance Operations (Observer Pattern active)"));

        JTextField statusField  = new JTextField("Compliant");
        JTextField notesField   = new JTextField("All filings up to date");
        JTextField policyIDField = new JTextField("POL001");

        // Get Compliance
        JButton getCompBtn = new JButton("Get Compliance Status");
        getCompBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            ComplianceDTO c = service.getComplianceStatus(country);
            output.setText("=== Compliance: " + country + " ===\n" + c.toString()
                + "\nStatus: " + c.getStatus()
                + "\nLast Audit: " + c.getLastAuditDate()
                + "\nNotes: " + c.getNotes());
        });

        // Update Compliance — fires Observer
        JButton updateCompBtn = new JButton("Update Compliance (fires Observer)");
        updateCompBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            String status  = statusField.getText().trim();
            String notes   = notesField.getText().trim();
            service.updateCompliance(country, status, notes);
            output.setText("[Observer Pattern fired]\nCompliance updated for: " + country
                + "\nNew Status: " + status
                + "\n\nObservers notified:\n  → HRSystem: reviewing HR policies\n"
                + "  → FinanceSystem: adjusting tax provisions\n\n(See console for Observer logs)");
        });

        // Get Legal Policies — shown in JTable
        JButton policiesBtn = new JButton("View Legal Policies");
        policiesBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            List<PolicyDTO> policies = service.getLegalPolicies(country);
            showPoliciesTable(policies, country);
        });

        // Update Policy
        JButton updatePolBtn = new JButton("Update Policy Status");
        updatePolBtn.addActionListener(e -> {
            String polID  = policyIDField.getText().trim();
            String status = statusField.getText().trim();
            service.updatePolicy(polID, status);
            output.setText("Policy " + polID + " updated to: " + status);
        });

        // Auto Legal Update — fires Observer
        JButton autoUpdateBtn = new JButton("Auto-Update Legal Changes");
        autoUpdateBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            service.autoUpdateLegalChanges(country);
            output.setText("[Observer Pattern fired]\nLegal changes auto-checked for: " + country
                + "\nObservers notified (HRSystem + FinanceSystem)\n(See console)");
        });

        // Compliance Report
        JButton reportBtn = new JButton("Generate Compliance Report");
        reportBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            ReportDTO r = service.generateComplianceReport(country);
            output.setText("=== " + r.getReportType() + " ===\n" + r.getContent());
        });

        form.add(new JLabel("New Status:")); form.add(statusField);
        form.add(new JLabel("Notes:")); form.add(notesField);
        form.add(new JLabel("Policy ID:")); form.add(policyIDField);
        form.add(getCompBtn);       form.add(updateCompBtn);
        form.add(policiesBtn);      form.add(updatePolBtn);
        form.add(autoUpdateBtn);    form.add(reportBtn);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════════════
    // TAB 5: ANALYTICS
    // ══════════════════════════════════════════════════════════════════

    private JPanel buildAnalyticsTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea output = new JTextArea(10, 50);
        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        form.setBorder(new TitledBorder("Workforce Analytics"));

        JComboBox<String> cc2Box = new JComboBox<>(COUNTRIES);

        JButton globalBtn = new JButton("Global Metrics");
        globalBtn.addActionListener(e -> {
            AnalyticsDTO a = service.getGlobalWorkforceMetrics();
            output.setText("=== Global Workforce Metrics ===\n" + a.toString()
                + "\n\nTotal Employees: " + a.getTotalEmployees()
                + "\nAvg Salary: " + String.format("%.2f", a.getAvgSalary())
                + "\nTurnover Rate: " + a.getTurnoverRate() + "%");
        });

        JButton countryBtn = new JButton("Country Metrics");
        countryBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            AnalyticsDTO a = service.getCountrySpecificMetrics(country);
            output.setText("=== Metrics: " + country + " ===\n" + a.toString());
        });

        JButton compareBtn = new JButton("Compare Regions");
        compareBtn.addActionListener(e -> {
            String cc1 = (String) globalCountrySelector.getSelectedItem();
            String cc2 = (String) cc2Box.getSelectedItem();
            service.compareRegions(cc1, cc2);
            AnalyticsDTO a1 = service.getCountrySpecificMetrics(cc1);
            AnalyticsDTO a2 = service.getCountrySpecificMetrics(cc2);
            output.setText("=== Region Comparison ===\n\n" + a1.toString() + "\n\n" + a2.toString());
        });

        form.add(globalBtn);
        form.add(countryBtn);
        form.add(new JLabel("Compare with:"));
        form.add(cc2Box);
        form.add(compareBtn);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════════════
    // TAB 6: BENEFITS
    // ══════════════════════════════════════════════════════════════════

    private JPanel buildBenefitsTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea output = new JTextArea(10, 50);
        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(new TitledBorder("Benefits & Compensation"));

        JTextField empField  = new JTextField("E001");
        JTextField planField = new JTextField("BP001");
        JTextField baseField = new JTextField("90000");
        JTextField bonusField = new JTextField("12000");
        JTextField currField  = new JTextField("INR");

        JButton getPlansBtn = new JButton("Get Benefit Plans");
        getPlansBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            List<BenefitPlanDTO> plans = service.getBenefitPlans(country);
            StringBuilder sb = new StringBuilder("Benefit Plans for " + country + ":\n");
            plans.forEach(p -> sb.append("  • ").append(p).append("\n").append("    ").append(p.getDescription()).append("\n"));
            output.setText(sb.toString());
        });

        JButton assignBtn = new JButton("Assign Benefit Plan");
        assignBtn.addActionListener(e -> {
            service.assignBenefitPlan(empField.getText().trim(), planField.getText().trim());
            output.setText("Plan " + planField.getText().trim() + " assigned to " + empField.getText().trim());
        });

        JButton getCompBtn = new JButton("Get Compensation");
        getCompBtn.addActionListener(e -> {
            CompensationDTO c = service.getCompensationDetails(empField.getText().trim());
            output.setText("=== Compensation ===\n" + c.toString()
                + "\nBase: " + c.getCurrency() + " " + c.getBaseSalary()
                + "\nBonus: " + c.getCurrency() + " " + c.getBonus());
        });

        JButton updateCompBtn = new JButton("Update Compensation");
        updateCompBtn.addActionListener(e -> {
            try {
                service.updateCompensation(empField.getText().trim(),
                    Double.parseDouble(baseField.getText().trim()),
                    Double.parseDouble(bonusField.getText().trim()),
                    currField.getText().trim());
                output.setText("Compensation updated for: " + empField.getText().trim());
            } catch (NumberFormatException ex) { showError("Invalid number."); }
        });

        JButton equityBtn = new JButton("Ensure Pay Equity");
        equityBtn.addActionListener(e -> {
            service.ensurePayEquity();
            output.setText("Pay equity check complete. See console for alerts.");
        });

        form.add(new JLabel("Employee ID:")); form.add(empField);
        form.add(new JLabel("Plan ID:"));     form.add(planField);
        form.add(new JLabel("Base Salary:")); form.add(baseField);
        form.add(new JLabel("Bonus:"));       form.add(bonusField);
        form.add(new JLabel("Currency:"));    form.add(currField);
        form.add(getPlansBtn);  form.add(assignBtn);
        form.add(getCompBtn);   form.add(updateCompBtn);
        form.add(equityBtn);    form.add(new JLabel(""));

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════════════
    // TAB 7: MOBILITY
    // ══════════════════════════════════════════════════════════════════

    private JPanel buildMobilityTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea output = new JTextArea(10, 50);
        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(new TitledBorder("Cross-Border Mobility & Transfers"));

        JTextField empField     = new JTextField("E001");
        JTextField toCountry    = new JTextField("US");
        JTextField visaType     = new JTextField("Work Permit");
        JTextField visaExpiry   = new JTextField("2027-12-31");

        JButton transferBtn = new JButton("Initiate Transfer");
        transferBtn.addActionListener(e -> {
            String from = (String) globalCountrySelector.getSelectedItem();
            service.initiateTransfer(empField.getText().trim(), from, toCountry.getText().trim());
            output.setText("[Factory Pattern used internally]\nTransfer initiated:\n"
                + "Employee: " + empField.getText().trim()
                + "\nFrom: " + from + "  →  To: " + toCountry.getText().trim());
        });

        JButton getMobilityBtn = new JButton("Get Mobility Details");
        getMobilityBtn.addActionListener(e -> {
            MobilityDTO m = service.getMobilityDetails(empField.getText().trim());
            output.setText("=== Mobility Record ===\n" + m.toString()
                + "\nStatus: " + m.getStatus());
        });

        JButton visaBtn = new JButton("Manage Visa");
        visaBtn.addActionListener(e -> {
            service.manageVisa(empField.getText().trim(),
                visaType.getText().trim(), visaExpiry.getText().trim());
            output.setText("[Factory Pattern used]\nVisa created:\n"
                + "Employee: " + empField.getText().trim()
                + "\nType: " + visaType.getText().trim()
                + "\nExpiry: " + visaExpiry.getText().trim()
                + "\nStatus: Pending");
        });

        JButton relocationBtn = new JButton("Track Relocation Benefits");
        relocationBtn.addActionListener(e -> {
            service.trackRelocationBenefits(empField.getText().trim());
            output.setText("Relocation benefits tracked for: " + empField.getText().trim());
        });

        JButton successionBtn = new JButton("Plan Succession");
        successionBtn.addActionListener(e -> {
            service.planSuccession(empField.getText().trim());
            output.setText("Succession plan created for: " + empField.getText().trim());
        });

        form.add(new JLabel("Employee ID:")); form.add(empField);
        form.add(new JLabel("To Country:"));  form.add(toCountry);
        form.add(new JLabel("Visa Type:"));   form.add(visaType);
        form.add(new JLabel("Visa Expiry:")); form.add(visaExpiry);
        form.add(transferBtn);    form.add(getMobilityBtn);
        form.add(visaBtn);        form.add(relocationBtn);
        form.add(successionBtn);  form.add(new JLabel(""));

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════════════
    // TAB 8: ADMIN CONTROL
    // ══════════════════════════════════════════════════════════════════

    private JPanel buildAdminTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea output = new JTextArea(10, 50);
        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(new TitledBorder("Centralized / Decentralized Admin Control"));

        JTextField policyIDField = new JTextField("POL001");
        JTextField userIDField   = new JTextField("ADMIN01");
        JTextField empAdminField = new JTextField("E007");

        JButton enableGlobalBtn = new JButton("Enable Global Policy");
        enableGlobalBtn.addActionListener(e -> {
            service.enableGlobalPolicy(policyIDField.getText().trim());
            output.setText("Global policy enabled: " + policyIDField.getText().trim());
        });

        JButton overrideBtn = new JButton("Override Local Policy");
        overrideBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            service.overrideLocalPolicy(country, policyIDField.getText().trim());
            output.setText("Local override set:\n"
                + "Country: " + country + "\nPolicy: " + policyIDField.getText().trim());
        });

        JButton validateBtn = new JButton("Validate Access");
        validateBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            boolean ok = service.validateAccess(userIDField.getText().trim(), country);
            output.setText("Access check:\nUser: " + userIDField.getText().trim()
                + "\nCountry: " + country
                + "\nResult: " + (ok ? "✓ ACCESS GRANTED" : "✗ ACCESS DENIED"));
        });

        JButton assignAdminBtn = new JButton("Assign Regional Admin");
        assignAdminBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            service.assignRegionalAdmin(empAdminField.getText().trim(), country);
            output.setText("Regional admin assigned:\n"
                + "Employee: " + empAdminField.getText().trim()
                + " → " + country);
        });

        form.add(new JLabel("Policy ID:"));      form.add(policyIDField);
        form.add(new JLabel("User ID:"));         form.add(userIDField);
        form.add(new JLabel("New Admin Emp ID:")); form.add(empAdminField);
        form.add(enableGlobalBtn); form.add(overrideBtn);
        form.add(validateBtn);     form.add(assignAdminBtn);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════════════
    // TAB 9: BENEFITS INTEGRATION (com.benefits.* + JAR bridge)
    // ══════════════════════════════════════════════════════════════════

    /**
     * This tab demonstrates the live integration with Benefits_Administration.
     * When running in standalone mode the buttons still work but show
     * fallback messages — no crash. When the Benefits bridge is wired in
     * (IntegratedMain), it shows real data from the Benefits subsystem.
     */
    private JPanel buildIntegrationTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Split: top = controls, centre = live enrollments table, bottom = output
        JTextArea output = new JTextArea(6, 60);
        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 12));
        output.setBackground(new Color(245, 255, 245));

        // ── Enrollment table (JTable) ──────────────────────────────────
        String[] cols = {"Employee ID", "Plan ID", "Status", "Submitted By"};
        DefaultTableModel enrollModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable enrollTable = new JTable(enrollModel);
        enrollTable.setRowHeight(22);
        JScrollPane tableScroll = new JScrollPane(enrollTable);
        tableScroll.setBorder(new TitledBorder("Live Enrollments (from Benefits subsystem)"));
        tableScroll.setPreferredSize(new Dimension(860, 160));

        // ── Controls panel ─────────────────────────────────────────────
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(new TitledBorder("Benefits Integration Controls"));

        JTextField empField     = new JTextField("E001");
        JTextField planField    = new JTextField("PLAN-HEALTH-001");
        JTextField eligEmpField = new JTextField("E002");
        JTextField eligPlanField= new JTextField("PLAN-DENTAL-001");

        // ── Button: Get live benefit plans from Benefits catalog ───────
        JButton getPlansBtn = new JButton("Get Plans (Benefits Catalog)");
        getPlansBtn.setBackground(new Color(70, 130, 180));
        getPlansBtn.setForeground(Color.WHITE);
        getPlansBtn.addActionListener(e -> {
            String country = (String) globalCountrySelector.getSelectedItem();
            List<BenefitPlanDTO> plans = service.getBenefitPlans(country);
            StringBuilder sb = new StringBuilder(
                "=== Benefit Plans for " + country + " ===\n");
            if (plans.isEmpty()) {
                sb.append("No plans found.\n");
            } else {
                plans.forEach(p -> sb.append("  [").append(p.getPlanID()).append("] ")
                    .append(p.getPlanName()).append("\n  ")
                    .append(p.getDescription()).append("\n\n"));
            }
            output.setText(sb.toString());
        });

        // ── Button: Enroll through Benefits EnrollmentFacade ──────────
        JButton enrollBtn = new JButton("Enroll via Benefits Subsystem");
        enrollBtn.setBackground(new Color(34, 139, 34));
        enrollBtn.setForeground(Color.WHITE);
        enrollBtn.addActionListener(e -> {
            String empID  = empField.getText().trim();
            String planID = planField.getText().trim();
            service.assignBenefitPlan(empID, planID);
            output.setText("[Integration] assignBenefitPlan called:\n"
                + "  Employee: " + empID + "\n  Plan: " + planID + "\n\n"
                + "In INTEGRATED mode this:\n"
                + "  1. Persists to in-memory repo (MultiCountry)\n"
                + "  2. Calls EnrollmentFacade.submitEnrollment() (Benefits)\n"
                + "  3. Runs EligibilityService strategies (Strategy pattern)\n"
                + "  4. Fires EnrollmentApprovedEvent → AuditEventListener\n"
                + "     + NotificationEventListener (Observer pattern)\n\n"
                + "(See console for full trace)");
            // Refresh table
            refreshEnrollmentTable(enrollModel);
        });

        // ── Button: Load all live enrollments into JTable ──────────────
        JButton loadTableBtn = new JButton("Refresh Enrollment Table");
        loadTableBtn.addActionListener(e -> {
            refreshEnrollmentTable(enrollModel);
            output.setText("Enrollment table refreshed from Benefits subsystem.");
        });

        // ── Button: Get enrollments for one employee ───────────────────
        JButton getEmpEnrollBtn = new JButton("Get Employee Enrollments");
        getEmpEnrollBtn.addActionListener(e -> {
            List<String> rows = service.getLiveEnrollments(empField.getText().trim());
            StringBuilder sb = new StringBuilder(
                "Enrollments for " + empField.getText().trim() + ":\n");
            rows.forEach(r -> sb.append("  • ").append(r).append("\n"));
            output.setText(sb.toString());
        });

        // ── Button: Check eligibility via Strategy pattern ─────────────
        JButton eligBtn = new JButton("Check Eligibility (Strategy Pattern)");
        eligBtn.setBackground(new Color(180, 100, 0));
        eligBtn.setForeground(Color.WHITE);
        eligBtn.addActionListener(e -> {
            String empID  = eligEmpField.getText().trim();
            String planID = eligPlanField.getText().trim();
            boolean eligible = service.checkBenefitsEligibility(empID, planID);
            output.setText("[Strategy Pattern check]\n"
                + "Employee: " + empID + "  |  Plan: " + planID + "\n\n"
                + "Result: " + (eligible
                    ? "✓ ELIGIBLE — all strategies passed"
                    : "✗ NOT ELIGIBLE — one or more strategies failed")
                + "\n\nStrategies run by EligibilityServiceImpl:\n"
                + "  1. EmploymentTypeEligibilityStrategy — must be FULL_TIME\n"
                + "  2. SalaryBandEligibilityStrategy     — salary band check\n"
                + "  3. WaitingPeriodEligibilityStrategy  — tenure in months\n\n"
                + "(See console for strategy details)");
        });

        // ── Button: Sync compensation → Benefits profile ───────────────
        JButton syncBtn = new JButton("Sync Compensation → Benefits Profile");
        syncBtn.addActionListener(e -> {
            CompensationDTO comp = service.getCompensationDetails(empField.getText().trim());
            service.updateCompensation(
                comp.getEmployeeID(), comp.getBaseSalary(),
                comp.getBonus(), comp.getCurrency());
            output.setText("[Integration] Compensation synced to Benefits EmployeeProfile:\n"
                + "  Employee: " + comp.getEmployeeID() + "\n"
                + "  Base: " + comp.getCurrency() + " " + comp.getBaseSalary() + "\n"
                + "  Bonus: " + comp.getBonus() + "\n\n"
                + "BenefitsProfileFacade.updateProfile() called so that\n"
                + "SalaryBandEligibilityStrategy uses the latest salary.");
        });

        // Layout form
        form.add(new JLabel("Employee ID:"));    form.add(empField);
        form.add(new JLabel("Plan ID:"));         form.add(planField);
        form.add(new JLabel("Elig. Emp ID:"));    form.add(eligEmpField);
        form.add(new JLabel("Elig. Plan ID:"));   form.add(eligPlanField);
        form.add(getPlansBtn);   form.add(enrollBtn);
        form.add(loadTableBtn);  form.add(getEmpEnrollBtn);
        form.add(eligBtn);       form.add(syncBtn);

        // ── Integration architecture legend ────────────────────────────
        JLabel legend = new JLabel(
            "<html><b>Integration flow:</b> "
            + "MultiCountryService → BenefitsSubsystemBridge → BenefitsCatalogFacade / EnrollmentFacade / EligibilityService<br>"
            + "Observer bridge: ComplianceManager → BenefitsEventBridge → BenefitsEventPublisher → AuditEventListener + NotificationEventListener"
            + "</html>");
        legend.setFont(new Font("SansSerif", Font.PLAIN, 11));
        legend.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JPanel centre = new JPanel(new BorderLayout(5, 5));
        centre.add(tableScroll, BorderLayout.NORTH);
        centre.add(new JScrollPane(output), BorderLayout.CENTER);
        centre.add(legend, BorderLayout.SOUTH);

        panel.add(form, BorderLayout.NORTH);
        panel.add(centre, BorderLayout.CENTER);
        return panel;
    }

    /** Repopulates the enrollment JTable from the Benefits subsystem */
    private void refreshEnrollmentTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<String> all = service.getAllLiveEnrollments();
        for (String row : all) {
            // Row format: "Emp: X | Plan: Y | Status: Z | By: W"
            String[] parts = row.split("\\|");
            String[] cells = new String[4];
            for (int i = 0; i < Math.min(parts.length, 4); i++) {
                cells[i] = parts[i].replaceAll("Emp:|Plan:|Status:|By:", "").trim();
            }
            model.addRow(cells);
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // HELPER: Show Legal Policies in a JTable popup
    // ══════════════════════════════════════════════════════════════════

    private void showPoliciesTable(List<PolicyDTO> policies, String country) {
        String[] columns = {"Policy ID", "Policy Name", "Status", "Country"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        for (PolicyDTO p : policies) {
            model.addRow(new Object[]{p.getPolicyID(), p.getPolicyName(), p.getStatus(), p.getCountryCode()});
        }
        JTable table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(500, 200));

        JOptionPane.showMessageDialog(this, scroll,
            "Legal Policies — " + country, JOptionPane.INFORMATION_MESSAGE);
    }

    // ══════════════════════════════════════════════════════════════════
    // HELPER: Error dialog
    // ══════════════════════════════════════════════════════════════════

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input Error", JOptionPane.ERROR_MESSAGE);
    }
}

package com.hrms.repository;

import com.hrms.db.repositories.multicountry.*;

import java.util.*;

/**
 * MultiCountryRepositoryImpl
 *
 * Implements IMultiCountryRepository using in-memory HashMaps to simulate
 * a database. In a real system, each method would execute SQL/ORM queries.
 *
 * This class is the DATA ACCESS LAYER — it only stores and retrieves data.
 * Business logic lives in the Service layer.
 */
public class MultiCountryRepositoryImpl implements IMultiCountryRepository {

    // ── In-memory stores (simulate DB tables) ─────────────────────────────
    private final Map<String, HRPolicyDTO>          hrPolicies      = new HashMap<>();
    private final Map<String, List<EmploymentTypeDTO>> empTypes      = new HashMap<>();
    private final Map<String, WorkingHoursDTO>      workingHours    = new HashMap<>();
    private final Map<String, OvertimeDTO>          overtimeRules   = new HashMap<>();

    private final Map<String, PayrollDTO>           payrolls        = new HashMap<>(); // key: empID_country
    private final Map<String, ExchangeRateDTO>      exchangeRates   = new HashMap<>(); // key: FROM_TO
    private final Map<String, TaxRegimeDTO>         taxRegimes      = new HashMap<>();

    private final Map<String, LocaleDTO>            locales         = new HashMap<>();
    private final Map<String, String>               userLanguages   = new HashMap<>(); // empID → langCode
    private final Map<String, CalendarDTO>          calendars       = new HashMap<>();

    private final Map<String, ComplianceDTO>        complianceMap   = new HashMap<>();
    private final Map<String, List<PolicyDTO>>      legalPolicies   = new HashMap<>();
    private final Map<String, PolicyDTO>            allPolicies     = new HashMap<>(); // policyID → policy

    private final Map<String, List<BenefitPlanDTO>> benefitPlans    = new HashMap<>();
    private final Map<String, String>               empBenefits     = new HashMap<>(); // empID → planID
    private final Map<String, CompensationDTO>      compensations   = new HashMap<>();

    private final Map<String, MobilityDTO>          mobilityRecords = new HashMap<>();
    private final Map<String, VisaDTO>              visaRecords     = new HashMap<>();

    private final Map<String, String>               regionalAdmins  = new HashMap<>(); // empID → country
    private final Set<String>                       globalPolicies  = new HashSet<>();
    private final Map<String, Set<String>>          accessControl   = new HashMap<>(); // userID → countries

    // Constructor — seeds demo data so the UI has something to display
    public MultiCountryRepositoryImpl() {
        seedData();
    }

    // ── Seed demo data ─────────────────────────────────────────────────────
    private void seedData() {

        // ══════════════════════════════════════════════════════════════════
        // HR POLICIES  (6 countries)
        // ══════════════════════════════════════════════════════════════════
        hrPolicies.put("IN", new HRPolicyDTO("IN", "India HR Policy",
            "Complies with Indian Labour Law, Factories Act & Shops Act", "2024-01-01"));
        hrPolicies.put("US", new HRPolicyDTO("US", "US HR Policy",
            "Complies with FLSA, Title VII, ADA & FMLA", "2024-01-01"));
        hrPolicies.put("DE", new HRPolicyDTO("DE", "Germany HR Policy",
            "Complies with Arbeitsrecht, Betriebsverfassungsgesetz & GDPR", "2024-01-01"));
        hrPolicies.put("JP", new HRPolicyDTO("JP", "Japan HR Policy",
            "Complies with Labour Standards Act & Industrial Safety Law", "2024-03-01"));
        hrPolicies.put("GB", new HRPolicyDTO("GB", "UK HR Policy",
            "Complies with Employment Rights Act & Equality Act 2010", "2024-01-01"));
        hrPolicies.put("AU", new HRPolicyDTO("AU", "Australia HR Policy",
            "Complies with Fair Work Act & National Employment Standards", "2024-01-01"));

        // ══════════════════════════════════════════════════════════════════
        // EMPLOYMENT TYPES
        // ══════════════════════════════════════════════════════════════════
        empTypes.put("IN", Arrays.asList(
            new EmploymentTypeDTO("IN", "Full-Time",  "Standard 40h/week, permanent"),
            new EmploymentTypeDTO("IN", "Contract",   "Fixed-term, 6-24 months"),
            new EmploymentTypeDTO("IN", "Internship", "Trainee, under 6 months"),
            new EmploymentTypeDTO("IN", "Part-Time",  "Under 20h/week")
        ));
        empTypes.put("US", Arrays.asList(
            new EmploymentTypeDTO("US", "Full-Time Exempt",     "Salaried, FLSA exempt"),
            new EmploymentTypeDTO("US", "Full-Time Non-Exempt", "Hourly, overtime eligible"),
            new EmploymentTypeDTO("US", "Part-Time",            "Under 30h/week"),
            new EmploymentTypeDTO("US", "Contract / 1099",      "Independent contractor")
        ));
        empTypes.put("DE", Arrays.asList(
            new EmploymentTypeDTO("DE", "Unbefristet",  "Permanent, no end date"),
            new EmploymentTypeDTO("DE", "Befristet",    "Fixed-term contract"),
            new EmploymentTypeDTO("DE", "Minijob",      "Up to €538/month, tax-free"),
            new EmploymentTypeDTO("DE", "Werkvertrag",  "Project-based service contract")
        ));
        empTypes.put("JP", Arrays.asList(
            new EmploymentTypeDTO("JP", "Seishain",    "Regular full-time employee"),
            new EmploymentTypeDTO("JP", "Keiyaku-sha", "Fixed-term contract worker"),
            new EmploymentTypeDTO("JP", "Haken",       "Dispatched/agency worker"),
            new EmploymentTypeDTO("JP", "Arubaito",    "Part-time / side job")
        ));
        empTypes.put("GB", Arrays.asList(
            new EmploymentTypeDTO("GB", "Permanent",  "Indefinite contract"),
            new EmploymentTypeDTO("GB", "Fixed-Term", "Specified end date"),
            new EmploymentTypeDTO("GB", "Zero-Hours", "No guaranteed hours"),
            new EmploymentTypeDTO("GB", "Freelance",  "Self-employed contractor")
        ));
        empTypes.put("AU", Arrays.asList(
            new EmploymentTypeDTO("AU", "Permanent Full-Time", "38h/week, all NES entitlements"),
            new EmploymentTypeDTO("AU", "Permanent Part-Time", "Regular reduced hours"),
            new EmploymentTypeDTO("AU", "Casual",              "No guaranteed hours, casual loading")
        ));

        // ══════════════════════════════════════════════════════════════════
        // WORKING HOURS
        // ══════════════════════════════════════════════════════════════════
        workingHours.put("IN", new WorkingHoursDTO("IN", 9, 5));
        workingHours.put("US", new WorkingHoursDTO("US", 8, 5));
        workingHours.put("DE", new WorkingHoursDTO("DE", 8, 5));
        workingHours.put("JP", new WorkingHoursDTO("JP", 8, 5));
        workingHours.put("GB", new WorkingHoursDTO("GB", 8, 5));
        workingHours.put("AU", new WorkingHoursDTO("AU", 8, 5));

        // ══════════════════════════════════════════════════════════════════
        // OVERTIME RULES
        // ══════════════════════════════════════════════════════════════════
        overtimeRules.put("IN", new OvertimeDTO("IN", 2.0,  20));  // Double pay, max 20h/week
        overtimeRules.put("US", new OvertimeDTO("US", 1.5,  16));  // Time-and-a-half
        overtimeRules.put("DE", new OvertimeDTO("DE", 1.25, 10));  // 25% premium, strictly capped
        overtimeRules.put("JP", new OvertimeDTO("JP", 1.25, 45));  // 36-Kyotei agreement cap
        overtimeRules.put("GB", new OvertimeDTO("GB", 1.5,  12));
        overtimeRules.put("AU", new OvertimeDTO("AU", 1.5,  14));

        // ══════════════════════════════════════════════════════════════════
        // PAYROLL  (15 employees across 6 countries)
        // ══════════════════════════════════════════════════════════════════
        // India employees (INR)
        payrolls.put("E001_IN", new PayrollDTO("E001", "IN", 95000,  "INR", "2025-04", 66500));
        payrolls.put("E009_IN", new PayrollDTO("E009", "IN", 72000,  "INR", "2025-04", 50400));
        payrolls.put("E012_IN", new PayrollDTO("E012", "IN", 110000, "INR", "2025-04", 77000));
        payrolls.put("E015_IN", new PayrollDTO("E015", "IN", 42000,  "INR", "2025-04", 29400)); // junior — pay equity alert

        // US employees (USD)
        payrolls.put("E002_US", new PayrollDTO("E002", "US", 6800,  "USD", "2025-04", 5304));
        payrolls.put("E010_US", new PayrollDTO("E010", "US", 6200,  "USD", "2025-04", 4836));
        payrolls.put("E013_US", new PayrollDTO("E013", "US", 3800,  "USD", "2025-04", 2964)); // below avg — pay equity alert

        // Germany employees (EUR)
        payrolls.put("E003_DE", new PayrollDTO("E003", "DE", 5200,  "EUR", "2025-04", 3016));
        payrolls.put("E011_DE", new PayrollDTO("E011", "DE", 4400,  "EUR", "2025-04", 2552));

        // Japan employees (JPY)
        payrolls.put("E004_JP", new PayrollDTO("E004", "JP", 520000, "JPY", "2025-04", 374400));

        // UK employees (GBP)
        payrolls.put("E005_GB", new PayrollDTO("E005", "GB", 5200,  "GBP", "2025-04", 3120));
        payrolls.put("E014_GB", new PayrollDTO("E014", "GB", 4800,  "GBP", "2025-04", 2880));

        // Australia employees (AUD)
        payrolls.put("E006_AU", new PayrollDTO("E006", "AU", 7500,  "AUD", "2025-04", 5175));

        // ══════════════════════════════════════════════════════════════════
        // EXCHANGE RATES
        // ══════════════════════════════════════════════════════════════════
        exchangeRates.put("USD_INR", new ExchangeRateDTO("USD", "INR", 83.50));
        exchangeRates.put("EUR_INR", new ExchangeRateDTO("EUR", "INR", 90.20));
        exchangeRates.put("GBP_INR", new ExchangeRateDTO("GBP", "INR", 105.60));
        exchangeRates.put("JPY_INR", new ExchangeRateDTO("JPY", "INR", 0.56));
        exchangeRates.put("AUD_INR", new ExchangeRateDTO("AUD", "INR", 54.30));
        exchangeRates.put("USD_EUR", new ExchangeRateDTO("USD", "EUR", 0.92));
        exchangeRates.put("EUR_USD", new ExchangeRateDTO("EUR", "USD", 1.09));
        exchangeRates.put("GBP_USD", new ExchangeRateDTO("GBP", "USD", 1.27));
        exchangeRates.put("USD_GBP", new ExchangeRateDTO("USD", "GBP", 0.79));
        exchangeRates.put("JPY_USD", new ExchangeRateDTO("JPY", "USD", 0.0067));
        exchangeRates.put("USD_JPY", new ExchangeRateDTO("USD", "JPY", 149.50));
        exchangeRates.put("AUD_USD", new ExchangeRateDTO("AUD", "USD", 0.65));
        exchangeRates.put("USD_AUD", new ExchangeRateDTO("USD", "AUD", 1.54));
        exchangeRates.put("EUR_GBP", new ExchangeRateDTO("EUR", "GBP", 0.86));

        // ══════════════════════════════════════════════════════════════════
        // TAX REGIMES
        // ══════════════════════════════════════════════════════════════════
        taxRegimes.put("IN", new TaxRegimeDTO("IN", 30.0,  "Progressive (New Regime)"));
        taxRegimes.put("US", new TaxRegimeDTO("US", 22.0,  "Progressive (Federal)"));
        taxRegimes.put("DE", new TaxRegimeDTO("DE", 42.0,  "Progressive (Spitzensteuersatz)"));
        taxRegimes.put("JP", new TaxRegimeDTO("JP", 33.0,  "Progressive (Shotokuzei)"));
        taxRegimes.put("GB", new TaxRegimeDTO("GB", 40.0,  "Progressive (Higher Rate Band)"));
        taxRegimes.put("AU", new TaxRegimeDTO("AU", 32.5,  "Progressive (Resident Scale)"));

        // ══════════════════════════════════════════════════════════════════
        // LOCALES
        // ══════════════════════════════════════════════════════════════════
        locales.put("en_IN", new LocaleDTO("en_IN", "English",    "Asia/Kolkata",        "dd/MM/yyyy"));
        locales.put("hi_IN", new LocaleDTO("hi_IN", "Hindi",      "Asia/Kolkata",        "dd/MM/yyyy"));
        locales.put("en_US", new LocaleDTO("en_US", "English",    "America/New_York",    "MM/dd/yyyy"));
        locales.put("de_DE", new LocaleDTO("de_DE", "German",     "Europe/Berlin",       "dd.MM.yyyy"));
        locales.put("ja_JP", new LocaleDTO("ja_JP", "Japanese",   "Asia/Tokyo",          "yyyy/MM/dd"));
        locales.put("en_GB", new LocaleDTO("en_GB", "English",    "Europe/London",       "dd/MM/yyyy"));
        locales.put("en_AU", new LocaleDTO("en_AU", "English",    "Australia/Sydney",    "dd/MM/yyyy"));

        // ══════════════════════════════════════════════════════════════════
        // REGIONAL CALENDARS
        // ══════════════════════════════════════════════════════════════════
        calendars.put("IN", new CalendarDTO("IN", "Gregorian", Arrays.asList(
            "2025-01-26 Republic Day",
            "2025-03-17 Holi",
            "2025-04-14 Dr. Ambedkar Jayanti",
            "2025-08-15 Independence Day",
            "2025-10-02 Gandhi Jayanti",
            "2025-10-24 Diwali",
            "2025-11-05 Diwali Holiday",
            "2025-12-25 Christmas"
        )));
        calendars.put("US", new CalendarDTO("US", "Gregorian", Arrays.asList(
            "2025-01-01 New Year's Day",
            "2025-01-20 Martin Luther King Jr Day",
            "2025-02-17 Presidents' Day",
            "2025-05-26 Memorial Day",
            "2025-07-04 Independence Day",
            "2025-09-01 Labor Day",
            "2025-11-27 Thanksgiving Day",
            "2025-12-25 Christmas Day"
        )));
        calendars.put("DE", new CalendarDTO("DE", "Gregorian", Arrays.asList(
            "2025-01-01 Neujahr",
            "2025-04-18 Karfreitag",
            "2025-04-21 Ostermontag",
            "2025-05-01 Tag der Arbeit",
            "2025-10-03 Tag der Deutschen Einheit",
            "2025-12-25 1. Weihnachtstag",
            "2025-12-26 2. Weihnachtstag"
        )));
        calendars.put("JP", new CalendarDTO("JP", "Gregorian", Arrays.asList(
            "2025-01-01 New Year",
            "2025-01-13 Coming-of-Age Day",
            "2025-02-11 National Foundation Day",
            "2025-03-20 Vernal Equinox",
            "2025-04-29 Showa Day",
            "2025-05-03 Constitution Day",
            "2025-08-11 Mountain Day",
            "2025-09-15 Respect for the Aged Day",
            "2025-11-03 Culture Day",
            "2025-12-23 Emperor's Birthday"
        )));
        calendars.put("GB", new CalendarDTO("GB", "Gregorian", Arrays.asList(
            "2025-01-01 New Year's Day",
            "2025-04-18 Good Friday",
            "2025-04-21 Easter Monday",
            "2025-05-05 Early May Bank Holiday",
            "2025-05-26 Spring Bank Holiday",
            "2025-08-25 Summer Bank Holiday",
            "2025-12-25 Christmas Day",
            "2025-12-26 Boxing Day"
        )));
        calendars.put("AU", new CalendarDTO("AU", "Gregorian", Arrays.asList(
            "2025-01-01 New Year's Day",
            "2025-01-27 Australia Day",
            "2025-04-18 Good Friday",
            "2025-04-25 ANZAC Day",
            "2025-06-09 Queen's Birthday",
            "2025-12-25 Christmas Day",
            "2025-12-26 Boxing Day"
        )));

        // ══════════════════════════════════════════════════════════════════
        // COMPLIANCE  (varied statuses for demo interest)
        // ══════════════════════════════════════════════════════════════════
        complianceMap.put("IN", new ComplianceDTO("IN", "Compliant",
            "2025-03-10", "PF, ESI, TDS filings current. Shops Act registration valid."));
        complianceMap.put("US", new ComplianceDTO("US", "Compliant",
            "2025-02-15", "ACA, ERISA, OSHA filings complete. EEO-1 submitted."));
        complianceMap.put("DE", new ComplianceDTO("DE", "Under Review",
            "2025-03-20", "GDPR audit initiated. Works Council consultation pending."));
        complianceMap.put("JP", new ComplianceDTO("JP", "Non-Compliant",
            "2025-01-05", "36-Agreement renewal overdue. Overtime cap breached in Q4 2024."));
        complianceMap.put("GB", new ComplianceDTO("GB", "Compliant",
            "2025-02-28", "PAYE, NIC submissions current. IR35 review completed."));
        complianceMap.put("AU", new ComplianceDTO("AU", "Under Review",
            "2025-03-01", "Modern Award reclassification in progress. STP Phase 2 audit pending."));

        // ══════════════════════════════════════════════════════════════════
        // LEGAL POLICIES
        // ══════════════════════════════════════════════════════════════════
        PolicyDTO p01 = new PolicyDTO("POL001", "Anti-Harassment Policy",         "Active",   "IN");
        PolicyDTO p02 = new PolicyDTO("POL002", "Maternity & Paternity Leave",     "Active",   "IN");
        PolicyDTO p03 = new PolicyDTO("POL003", "Provident Fund Compliance",       "Active",   "IN");
        PolicyDTO p04 = new PolicyDTO("POL004", "POSH Act Compliance",             "Active",   "IN");
        PolicyDTO p05 = new PolicyDTO("POL005", "At-Will Employment Policy",       "Active",   "US");
        PolicyDTO p06 = new PolicyDTO("POL006", "FMLA Leave Policy",               "Active",   "US");
        PolicyDTO p07 = new PolicyDTO("POL007", "ADA Accommodation Policy",        "Active",   "US");
        PolicyDTO p08 = new PolicyDTO("POL008", "GDPR Data Privacy Policy",        "Pending",  "DE");
        PolicyDTO p09 = new PolicyDTO("POL009", "Works Council Agreement",         "Active",   "DE");
        PolicyDTO p10 = new PolicyDTO("POL010", "Parental Leave (BEEG)",           "Active",   "DE");
        PolicyDTO p11 = new PolicyDTO("POL011", "36-Kyotei Overtime Agreement",    "Expired",  "JP");
        PolicyDTO p12 = new PolicyDTO("POL012", "Annual Leave Policy (10 days)",   "Active",   "JP");
        PolicyDTO p13 = new PolicyDTO("POL013", "Equality Act Compliance",         "Active",   "GB");
        PolicyDTO p14 = new PolicyDTO("POL014", "IR35 Off-Payroll Policy",         "Active",   "GB");
        PolicyDTO p15 = new PolicyDTO("POL015", "Fair Work Act Compliance",        "Active",   "AU");

        legalPolicies.put("IN", Arrays.asList(p01, p02, p03, p04));
        legalPolicies.put("US", Arrays.asList(p05, p06, p07));
        legalPolicies.put("DE", Arrays.asList(p08, p09, p10));
        legalPolicies.put("JP", Arrays.asList(p11, p12));
        legalPolicies.put("GB", Arrays.asList(p13, p14));
        legalPolicies.put("AU", Arrays.asList(p15));

        for (PolicyDTO p : Arrays.asList(p01,p02,p03,p04,p05,p06,p07,
                                          p08,p09,p10,p11,p12,p13,p14,p15)) {
            allPolicies.put(p.getPolicyID(), p);
        }

        // ══════════════════════════════════════════════════════════════════
        // BENEFIT PLANS  (3-4 per country)
        // ══════════════════════════════════════════════════════════════════
        benefitPlans.put("IN", Arrays.asList(
            new BenefitPlanDTO("BP001", "PF + Gratuity",           "IN", "Provident Fund 12% + Gratuity after 5 years"),
            new BenefitPlanDTO("BP002", "Group Health Shield",      "IN", "Cashless hospitalisation, ₹5L family cover"),
            new BenefitPlanDTO("BP003", "NPS Tier-I Pension",       "IN", "National Pension Scheme, 10% employer contribution"),
            new BenefitPlanDTO("BP004", "Group Life Insurance",     "IN", "3× CTC term life cover + accidental death benefit")
        ));
        benefitPlans.put("US", Arrays.asList(
            new BenefitPlanDTO("BP005", "401(k) Retirement Plan",   "US", "6% employer match, Fidelity-managed"),
            new BenefitPlanDTO("BP006", "PPO Health Plan",          "US", "Blue Cross Blue Shield, $1,500 deductible"),
            new BenefitPlanDTO("BP007", "Dental Plus",              "US", "Preventive 100%, basic 80%, major 50%"),
            new BenefitPlanDTO("BP008", "Vision Care",              "US", "Annual eye exam + $150 frames allowance")
        ));
        benefitPlans.put("DE", Arrays.asList(
            new BenefitPlanDTO("BP009", "BAV Company Pension",      "DE", "Betriebliche Altersvorsorge, 4% employer top-up"),
            new BenefitPlanDTO("BP010", "GKV Statutory Health",     "DE", "Gesetzliche Krankenversicherung, 50% employer share"),
            new BenefitPlanDTO("BP011", "Accident Insurance (BG)",  "DE", "Berufsgenossenschaft mandatory coverage")
        ));
        benefitPlans.put("JP", Arrays.asList(
            new BenefitPlanDTO("BP012", "Shakai Hoken",             "JP", "Social insurance: health + pension, 50% employer"),
            new BenefitPlanDTO("BP013", "Kosei Nenkin",             "JP", "Employee pension insurance, 9.15% employer")
        ));
        benefitPlans.put("GB", Arrays.asList(
            new BenefitPlanDTO("BP014", "NEST Workplace Pension",   "GB", "Auto-enrolment, 3% employer minimum"),
            new BenefitPlanDTO("BP015", "BUPA Private Health",      "GB", "Private health cover, £0 excess for inpatient")
        ));
        benefitPlans.put("AU", Arrays.asList(
            new BenefitPlanDTO("BP016", "Super Guarantee (SGC)",    "AU", "11% superannuation guarantee, AustralianSuper"),
            new BenefitPlanDTO("BP017", "Medibank Private Cover",   "AU", "Hospital + extras private health insurance")
        ));

        // ══════════════════════════════════════════════════════════════════
        // COMPENSATION  (15 employees — varied to trigger pay equity alerts)
        // ══════════════════════════════════════════════════════════════════
        compensations.put("E001", new CompensationDTO("E001",  95000, 12000, "INR")); // India — Senior Dev
        compensations.put("E002", new CompensationDTO("E002",   6800,   800, "USD")); // US — Product Manager
        compensations.put("E003", new CompensationDTO("E003",   5200,   500, "EUR")); // Germany — Data Analyst
        compensations.put("E004", new CompensationDTO("E004", 520000, 50000, "JPY")); // Japan — UX Designer
        compensations.put("E005", new CompensationDTO("E005",   5200,   600, "GBP")); // UK — DevOps
        compensations.put("E006", new CompensationDTO("E006",   7500,   900, "AUD")); // Australia — Biz Analyst
        compensations.put("E007", new CompensationDTO("E007",   6000,   700, "USD")); // US → GB transfer
        compensations.put("E008", new CompensationDTO("E008",   7800,  1000, "USD")); // US — Finance Lead
        compensations.put("E009", new CompensationDTO("E009",  72000,  8000, "INR")); // India — HR Manager
        compensations.put("E010", new CompensationDTO("E010",   6200,   750, "USD")); // US — Backend Dev
        compensations.put("E011", new CompensationDTO("E011",   4400,   400, "EUR")); // Germany — QA
        compensations.put("E012", new CompensationDTO("E012", 110000, 15000, "INR")); // India — Data Scientist
        compensations.put("E013", new CompensationDTO("E013",   3800,   200, "USD")); // US — below avg (equity alert)
        compensations.put("E014", new CompensationDTO("E014",   4800,   500, "GBP")); // UK — Project Manager
        compensations.put("E015", new CompensationDTO("E015",  42000,  3000, "INR")); // India — junior (equity alert)

        // Benefit assignments
        empBenefits.put("E001", "BP001"); empBenefits.put("E009", "BP002");
        empBenefits.put("E012", "BP003"); empBenefits.put("E015", "BP001");
        empBenefits.put("E002", "BP005"); empBenefits.put("E007", "BP006");
        empBenefits.put("E010", "BP005"); empBenefits.put("E013", "BP007");
        empBenefits.put("E003", "BP009"); empBenefits.put("E011", "BP010");
        empBenefits.put("E004", "BP012");
        empBenefits.put("E005", "BP014"); empBenefits.put("E014", "BP015");
        empBenefits.put("E006", "BP016");

        // User language preferences
        userLanguages.put("E001", "en"); userLanguages.put("E009", "hi");
        userLanguages.put("E003", "de"); userLanguages.put("E011", "de");
        userLanguages.put("E004", "ja"); userLanguages.put("E005", "en");
        userLanguages.put("E002", "en"); userLanguages.put("E006", "en");

        // ══════════════════════════════════════════════════════════════════
        // MOBILITY & TRANSFERS
        // ══════════════════════════════════════════════════════════════════
        mobilityRecords.put("E001", new MobilityDTO("E001", "IN", "US", "In-Progress"));
        mobilityRecords.put("E004", new MobilityDTO("E004", "JP", "US", "Initiated"));
        mobilityRecords.put("E007", new MobilityDTO("E007", "US", "GB", "Completed"));
        mobilityRecords.put("E010", new MobilityDTO("E010", "US", "DE", "In-Progress"));
        mobilityRecords.put("E012", new MobilityDTO("E012", "IN", "AU", "Initiated"));

        // ══════════════════════════════════════════════════════════════════
        // VISA RECORDS
        // ══════════════════════════════════════════════════════════════════
        visaRecords.put("E001", new VisaDTO("E001", "US Work Permit (H1-B)", "2027-03-31", "Valid"));
        visaRecords.put("E004", new VisaDTO("E004", "US Work Permit (L1-A)", "2026-06-30", "Pending"));
        visaRecords.put("E007", new VisaDTO("E007", "UK Skilled Worker Visa","2028-01-31", "Valid"));
        visaRecords.put("E010", new VisaDTO("E010", "Germany Blue Card",      "2026-12-31", "Pending"));
        visaRecords.put("E012", new VisaDTO("E012", "Australia TSS 482 Visa","2027-09-30", "Valid"));

        // ══════════════════════════════════════════════════════════════════
        // ACCESS CONTROL  (role-based, for validateAccess demo)
        // ══════════════════════════════════════════════════════════════════
        accessControl.put("ADMIN01",    new HashSet<>(Arrays.asList("IN","US","DE","JP","GB","AU")));
        accessControl.put("HR_IN",      new HashSet<>(Arrays.asList("IN")));
        accessControl.put("HR_US",      new HashSet<>(Arrays.asList("US")));
        accessControl.put("HR_DE",      new HashSet<>(Arrays.asList("DE")));
        accessControl.put("REGIONAL01", new HashSet<>(Arrays.asList("IN","JP","AU")));
        accessControl.put("FINANCE01",  new HashSet<>(Arrays.asList("IN","US","DE","JP","GB","AU")));
        accessControl.put("VIEWER01",   new HashSet<>(Arrays.asList("IN")));  // limited viewer

        // Regional admin assignments
        regionalAdmins.put("E005", "GB");
        regionalAdmins.put("E006", "AU");
        regionalAdmins.put("E008", "US");
        regionalAdmins.put("E009", "IN");

        System.out.println("[REPO] Seed data loaded: 6 countries, 15 employees, "
            + payrolls.size() + " payrolls, "
            + exchangeRates.size() + " exchange rates, "
            + allPolicies.size() + " policies.");
    }

    // ══════════════════════════════════════════════════════════════════════
    // 1. HR POLICIES
    // ══════════════════════════════════════════════════════════════════════

    @Override
    public HRPolicyDTO getHRPolicy(String countryCode) {
        return hrPolicies.getOrDefault(countryCode,
            new HRPolicyDTO(countryCode, "Default Policy", "No specific policy configured", "N/A"));
    }

    @Override
    public void createHRPolicy(HRPolicyDTO policy) {
        hrPolicies.put(policy.getCountryCode(), policy);
        System.out.println("[REPO] HR Policy created for: " + policy.getCountryCode());
    }

    @Override
    public void updateHRPolicy(HRPolicyDTO policy) {
        hrPolicies.put(policy.getCountryCode(), policy);
        System.out.println("[REPO] HR Policy updated for: " + policy.getCountryCode());
    }

    @Override
    public List<EmploymentTypeDTO> getEmploymentTypes(String countryCode) {
        return empTypes.getOrDefault(countryCode, new ArrayList<>());
    }

    @Override
    public void configureWorkingHours(String countryCode, WorkingHoursDTO hours) {
        workingHours.put(countryCode, hours);
        System.out.println("[REPO] Working hours configured for: " + countryCode);
    }

    @Override
    public void configureOvertimeRules(String countryCode, OvertimeDTO overtime) {
        overtimeRules.put(countryCode, overtime);
        System.out.println("[REPO] Overtime rules configured for: " + countryCode);
    }

    // ══════════════════════════════════════════════════════════════════════
    // 2. PAYROLL & CURRENCY
    // ══════════════════════════════════════════════════════════════════════

    @Override
    public PayrollDTO getPayrollDetails(String employeeID, String countryCode) {
        String key = employeeID + "_" + countryCode;
        return payrolls.getOrDefault(key,
            new PayrollDTO(employeeID, countryCode, 0, "N/A", "N/A", 0));
    }

    @Override
    public void processPayroll(String countryCode, String payrollPeriod) {
        // Simulate processing: apply tax deductions to all employees in that country
        payrolls.values().stream()
            .filter(p -> p.getCountryCode().equals(countryCode))
            .forEach(p -> {
                TaxRegimeDTO tax = taxRegimes.getOrDefault(countryCode, new TaxRegimeDTO(countryCode, 0, "None"));
                double net = p.getBaseSalary() * (1 - tax.getTaxRate() / 100);
                p.setNetPay(net);
                p.setPayrollPeriod(payrollPeriod);
            });
        System.out.println("[REPO] Payroll processed for: " + countryCode + " | Period: " + payrollPeriod);
    }

    @Override
    public ExchangeRateDTO getExchangeRate(String fromCurrency, String toCurrency) {
        String key = fromCurrency + "_" + toCurrency;
        return exchangeRates.getOrDefault(key,
            new ExchangeRateDTO(fromCurrency, toCurrency, 1.0));
    }

    @Override
    public void updateExchangeRate(ExchangeRateDTO rate) {
        String key = rate.getFromCurrency() + "_" + rate.getToCurrency();
        exchangeRates.put(key, rate);
        System.out.println("[REPO] Exchange rate updated: " + rate);
    }

    @Override
    public TaxRegimeDTO getTaxRules(String countryCode) {
        return taxRegimes.getOrDefault(countryCode,
            new TaxRegimeDTO(countryCode, 0, "Unknown"));
    }

    @Override
    public void applyDeductions(String employeeID) {
        // Find the employee's payroll and apply tax deduction
        payrolls.forEach((key, p) -> {
            if (p.getEmployeeID().equals(employeeID)) {
                TaxRegimeDTO tax = taxRegimes.getOrDefault(p.getCountryCode(),
                    new TaxRegimeDTO(p.getCountryCode(), 0, "None"));
                p.setNetPay(p.getBaseSalary() * (1 - tax.getTaxRate() / 100));
                System.out.println("[REPO] Deductions applied for: " + employeeID);
            }
        });
    }

    @Override
    public ReportDTO generateGlobalPayrollReport() {
        StringBuilder sb = new StringBuilder();
        payrolls.values().forEach(p -> sb.append(p).append("\n"));
        return new ReportDTO("RPT-PAY-GLOBAL", "Global Payroll",
            sb.toString(), java.time.LocalDate.now().toString());
    }

    // ══════════════════════════════════════════════════════════════════════
    // 3. LANGUAGE & LOCALE
    // ══════════════════════════════════════════════════════════════════════

    @Override
    public LocaleDTO getLocale(String localeCode) {
        return locales.getOrDefault(localeCode,
            new LocaleDTO(localeCode, "Unknown", "UTC", "dd/MM/yyyy"));
    }

    @Override
    public void updateLocale(LocaleDTO locale) {
        locales.put(locale.getLocaleCode(), locale);
        System.out.println("[REPO] Locale updated: " + locale.getLocaleCode());
    }

    @Override
    public List<LanguagePackDTO> getSupportedLanguages(String countryCode) {
        // Simple mapping; extensible to a proper table
        Map<String, List<LanguagePackDTO>> langMap = new HashMap<>();
        langMap.put("IN", Arrays.asList(
            new LanguagePackDTO("en", "English", true),
            new LanguagePackDTO("hi", "Hindi",   false)
        ));
        langMap.put("US", Arrays.asList(
            new LanguagePackDTO("en", "English", true),
            new LanguagePackDTO("es", "Spanish", false)
        ));
        langMap.put("DE", Arrays.asList(
            new LanguagePackDTO("de", "German",  true),
            new LanguagePackDTO("en", "English", false)
        ));
        return langMap.getOrDefault(countryCode, Arrays.asList(
            new LanguagePackDTO("en", "English", true)
        ));
    }

    @Override
    public void setUserLanguage(String employeeID, String languageCode) {
        userLanguages.put(employeeID, languageCode);
        System.out.println("[REPO] Language set for " + employeeID + ": " + languageCode);
    }

    @Override
    public CalendarDTO getRegionalCalendar(String countryCode) {
        return calendars.getOrDefault(countryCode,
            new CalendarDTO(countryCode, "Gregorian", new ArrayList<>()));
    }

    @Override
    public void updateDateFormat(String countryCode, String format) {
        LocaleDTO locale = locales.values().stream()
            .filter(l -> l.getLocaleCode().contains(countryCode.toLowerCase()))
            .findFirst()
            .orElse(null);
        if (locale != null) locale.setDateFormat(format);
        System.out.println("[REPO] Date format updated for " + countryCode + ": " + format);
    }

    // ══════════════════════════════════════════════════════════════════════
    // 4. COMPLIANCE
    // ══════════════════════════════════════════════════════════════════════

    @Override
    public ComplianceDTO getComplianceStatus(String countryCode) {
        return complianceMap.getOrDefault(countryCode,
            new ComplianceDTO(countryCode, "Unknown", "N/A", "No data"));
    }

    @Override
    public void updateCompliance(String countryCode, ComplianceDTO compliance) {
        complianceMap.put(countryCode, compliance);
        System.out.println("[REPO] Compliance updated for: " + countryCode);
    }

    @Override
    public List<PolicyDTO> getLegalPolicies(String countryCode) {
        return legalPolicies.getOrDefault(countryCode, new ArrayList<>());
    }

    @Override
    public void updatePolicy(String policyID, String status) {
        PolicyDTO p = allPolicies.get(policyID);
        if (p != null) {
            p.setStatus(status);
            System.out.println("[REPO] Policy " + policyID + " updated to: " + status);
        }
    }

    @Override
    public ReportDTO generateComplianceReport(String countryCode) {
        ComplianceDTO c = getComplianceStatus(countryCode);
        List<PolicyDTO> policies = getLegalPolicies(countryCode);
        StringBuilder sb = new StringBuilder(c.toString()).append("\nPolicies:\n");
        policies.forEach(p -> sb.append("  ").append(p).append("\n"));
        return new ReportDTO("RPT-COMP-" + countryCode, "Compliance Report",
            sb.toString(), java.time.LocalDate.now().toString());
    }

    @Override
    public void autoUpdateLegalChanges(String countryCode) {
        // Simulate auto-detection of legal changes
        ComplianceDTO c = complianceMap.getOrDefault(countryCode,
            new ComplianceDTO(countryCode, "Compliant", "N/A", ""));
        c.setLastAuditDate(java.time.LocalDate.now().toString());
        c.setNotes(c.getNotes() + " | Auto-checked on " + java.time.LocalDate.now());
        complianceMap.put(countryCode, c);
        System.out.println("[REPO] Legal changes auto-checked for: " + countryCode);
    }

    // ══════════════════════════════════════════════════════════════════════
    // 5. ANALYTICS
    // ══════════════════════════════════════════════════════════════════════

    @Override
    public AnalyticsDTO getGlobalWorkforceMetrics() {
        int total = payrolls.size();
        double avg = payrolls.values().stream().mapToDouble(PayrollDTO::getBaseSalary).average().orElse(0);
        return new AnalyticsDTO("GLOBAL", total, avg, 8.5);
    }

    @Override
    public AnalyticsDTO getCountrySpecificMetrics(String countryCode) {
        long count = payrolls.values().stream().filter(p -> p.getCountryCode().equals(countryCode)).count();
        double avg  = payrolls.values().stream()
            .filter(p -> p.getCountryCode().equals(countryCode))
            .mapToDouble(PayrollDTO::getBaseSalary).average().orElse(0);
        return new AnalyticsDTO(countryCode, (int) count, avg, 6.0);
    }

    @Override
    public void generateAnalyticsDashboard() {
        System.out.println("[REPO] Analytics dashboard generated: " + getGlobalWorkforceMetrics());
    }

    @Override
    public void compareRegions(String countryCode1, String countryCode2) {
        AnalyticsDTO a1 = getCountrySpecificMetrics(countryCode1);
        AnalyticsDTO a2 = getCountrySpecificMetrics(countryCode2);
        System.out.println("[REPO] Comparison:\n  " + a1 + "\n  " + a2);
    }

    // ══════════════════════════════════════════════════════════════════════
    // 6. BENEFITS & COMPENSATION
    // ══════════════════════════════════════════════════════════════════════

    @Override
    public List<BenefitPlanDTO> getBenefitPlans(String countryCode) {
        return benefitPlans.getOrDefault(countryCode, new ArrayList<>());
    }

    @Override
    public void assignBenefitPlan(String employeeID, String planID) {
        empBenefits.put(employeeID, planID);
        System.out.println("[REPO] Benefit plan " + planID + " assigned to: " + employeeID);
    }

    @Override
    public CompensationDTO getCompensationDetails(String employeeID) {
        return compensations.getOrDefault(employeeID,
            new CompensationDTO(employeeID, 0, 0, "N/A"));
    }

    @Override
    public void updateCompensation(CompensationDTO compensation) {
        compensations.put(compensation.getEmployeeID(), compensation);
        System.out.println("[REPO] Compensation updated for: " + compensation.getEmployeeID());
    }

    @Override
    public void ensurePayEquity() {
        // Simulate equity check: log employees with below-average salary
        double globalAvg = compensations.values().stream()
            .mapToDouble(CompensationDTO::getBaseSalary).average().orElse(0);
        compensations.values().forEach(c -> {
            if (c.getBaseSalary() < globalAvg * 0.8) {
                System.out.println("[REPO] Pay equity alert for: " + c.getEmployeeID());
            }
        });
        System.out.println("[REPO] Pay equity check complete. Global avg: " + globalAvg);
    }

    // ══════════════════════════════════════════════════════════════════════
    // 7. MOBILITY & TRANSFERS
    // ══════════════════════════════════════════════════════════════════════

    @Override
    public void initiateTransfer(String employeeID, String fromCountry, String toCountry) {
        MobilityDTO m = new MobilityDTO(employeeID, fromCountry, toCountry, "Initiated");
        mobilityRecords.put(employeeID, m);
        System.out.println("[REPO] Transfer initiated: " + m);
    }

    @Override
    public MobilityDTO getMobilityDetails(String employeeID) {
        return mobilityRecords.getOrDefault(employeeID,
            new MobilityDTO(employeeID, "N/A", "N/A", "No record"));
    }

    @Override
    public void manageVisa(String employeeID, VisaDTO visa) {
        visaRecords.put(employeeID, visa);
        System.out.println("[REPO] Visa managed for: " + employeeID + " | " + visa);
    }

    @Override
    public void trackRelocationBenefits(String employeeID) {
        System.out.println("[REPO] Relocation benefits tracked for: " + employeeID
            + " | Plan: " + empBenefits.getOrDefault(employeeID, "None assigned"));
    }

    @Override
    public void planSuccession(String employeeID) {
        System.out.println("[REPO] Succession plan created for: " + employeeID);
    }

    // ══════════════════════════════════════════════════════════════════════
    // 8. CENTRALIZED / DECENTRALIZED CONTROL
    // ══════════════════════════════════════════════════════════════════════

    @Override
    public void enableGlobalPolicy(String policyID) {
        globalPolicies.add(policyID);
        System.out.println("[REPO] Global policy enabled: " + policyID);
    }

    @Override
    public void overrideLocalPolicy(String countryCode, String policyID) {
        // Mark that this country has a local override for the given policy
        System.out.println("[REPO] Local override set — " + countryCode + " overrides: " + policyID);
    }

    @Override
    public boolean validateAccess(String userID, String countryCode) {
        Set<String> allowed = accessControl.getOrDefault(userID, new HashSet<>());
        return allowed.contains(countryCode);
    }

    @Override
    public void assignRegionalAdmin(String employeeID, String countryCode) {
        regionalAdmins.put(employeeID, countryCode);
        accessControl.computeIfAbsent(employeeID, k -> new HashSet<>()).add(countryCode);
        System.out.println("[REPO] Regional admin assigned: " + employeeID + " → " + countryCode);
    }
}

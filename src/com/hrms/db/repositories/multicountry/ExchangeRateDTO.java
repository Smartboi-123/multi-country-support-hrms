package com.hrms.db.repositories.multicountry;

/** DTO for currency exchange rate between two currencies */
public class ExchangeRateDTO {
    private String fromCurrency;
    private String toCurrency;
    private double rate;

    public ExchangeRateDTO() {}

    public ExchangeRateDTO(String fromCurrency, String toCurrency, double rate) {
        this.fromCurrency = fromCurrency;
        this.toCurrency   = toCurrency;
        this.rate         = rate;
    }

    public String getFromCurrency()          { return fromCurrency; }
    public void setFromCurrency(String v)    { this.fromCurrency = v; }

    public String getToCurrency()            { return toCurrency; }
    public void setToCurrency(String v)      { this.toCurrency = v; }

    public double getRate()                  { return rate; }
    public void setRate(double v)            { this.rate = v; }

    @Override
    public String toString() {
        return "[ExchangeRate] " + fromCurrency + " → " + toCurrency + " = " + rate;
    }
}

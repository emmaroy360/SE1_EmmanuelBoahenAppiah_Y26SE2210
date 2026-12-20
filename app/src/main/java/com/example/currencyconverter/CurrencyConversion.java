package com.example.currencyconverter;

import java.util.Locale;

public class CurrencyConversion {
    private double amount;
    private String targetCurrency;
    private double rate;
    private double convertedAmount;
    private String conversionDate;

    public CurrencyConversion(double amount, String targetCurrency, double rate, String conversionDate) {
        this.amount = amount;
        this.targetCurrency = targetCurrency;
        this.rate = rate;
        this.conversionDate = conversionDate;
        this.convertedAmount = amount * rate;
    }

    public double getAmount() {
        return amount;
    }

    public String getTargetCurrency() {
        return targetCurrency;
    }

    public double getRate() {
        return rate;
    }

    public double getConvertedAmount() {
        return convertedAmount;
    }

    public String getConversionDate() {
        return conversionDate;
    }

    public String getFormattedResult() {
        return String.format(Locale.US, "%.2f USD = %.2f %s", amount, convertedAmount, targetCurrency);
    }
}

package com.congestiontax.dto;

import java.util.List;

public class TaxCalculationResponse {

    private String vehicleType;
    private String city;
    private String currency;
    private int totalFee;
    private List<DailyBreakdown> dailyBreakdowns;

    public static class DailyBreakdown {
        private String date;
        private boolean taxExempt;
        private int dailyFee;
        private List<PassageEntry> passages;

        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }

        public boolean isTaxExempt() { return taxExempt; }
        public void setTaxExempt(boolean taxExempt) { this.taxExempt = taxExempt; }

        public int getDailyFee() { return dailyFee; }
        public void setDailyFee(int dailyFee) { this.dailyFee = dailyFee; }

        public List<PassageEntry> getPassages() { return passages; }
        public void setPassages(List<PassageEntry> passages) { this.passages = passages; }
    }

    public static class PassageEntry {
        private String timestamp;
        private int calculatedFee;
        /** The fee actually charged for this passage (0 if covered by the single-charge rule). */
        private int chargedFee;

        public String getTimestamp() { return timestamp; }
        public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

        public int getCalculatedFee() { return calculatedFee; }
        public void setCalculatedFee(int calculatedFee) { this.calculatedFee = calculatedFee; }

        public int getChargedFee() { return chargedFee; }
        public void setChargedFee(int chargedFee) { this.chargedFee = chargedFee; }
    }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public int getTotalFee() { return totalFee; }
    public void setTotalFee(int totalFee) { this.totalFee = totalFee; }

    public List<DailyBreakdown> getDailyBreakdowns() { return dailyBreakdowns; }
    public void setDailyBreakdowns(List<DailyBreakdown> dailyBreakdowns) { this.dailyBreakdowns = dailyBreakdowns; }
}

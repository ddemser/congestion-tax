package com.congestiontax.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

public class CityRules {

    private Long id;
    private String name;
    private String currency;
    private int maxDailyFee;
    /** Minutes for the single-charge window. Set to 0 to disable the rule entirely. */
    private int singleChargeWindowMinutes = 60;
    private List<String> exemptVehicleTypes;
    private List<Integer> exemptMonths;
    private List<TaxTimeSlot> taxTimeSlots;
    private List<ExemptDate> exemptDates;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public int getMaxDailyFee() { return maxDailyFee; }
    public void setMaxDailyFee(int maxDailyFee) { this.maxDailyFee = maxDailyFee; }

    public int getSingleChargeWindowMinutes() { return singleChargeWindowMinutes; }
    public void setSingleChargeWindowMinutes(int singleChargeWindowMinutes) { this.singleChargeWindowMinutes = singleChargeWindowMinutes; }

    public List<String> getExemptVehicleTypes() { return exemptVehicleTypes; }
    public void setExemptVehicleTypes(List<String> exemptVehicleTypes) { this.exemptVehicleTypes = exemptVehicleTypes; }

    public List<Integer> getExemptMonths() { return exemptMonths; }
    public void setExemptMonths(List<Integer> exemptMonths) { this.exemptMonths = exemptMonths; }

    public List<TaxTimeSlot> getTaxTimeSlots() { return taxTimeSlots; }
    public void setTaxTimeSlots(List<TaxTimeSlot> taxTimeSlots) { this.taxTimeSlots = taxTimeSlots; }

    public List<ExemptDate> getExemptDates() { return exemptDates; }
    public void setExemptDates(List<ExemptDate> exemptDates) { this.exemptDates = exemptDates; }

    public boolean isVehicleTypeExempt(VehicleType vehicleType) {
        return exemptVehicleTypes != null
                && exemptVehicleTypes.contains(vehicleType.name());
    }

    public boolean isMonthExempt(int month) {
        return exemptMonths != null && exemptMonths.contains(month);
    }

    public boolean isDateExempt(LocalDate date) {
        return exemptDates != null
                && exemptDates.stream().anyMatch(ed -> ed.getDate().equals(date));
    }

    public int getFeeForTime(LocalTime time) {
        if (taxTimeSlots == null) return 0;
        return taxTimeSlots.stream()
                .filter(slot -> slot.covers(time))
                .mapToInt(TaxTimeSlot::getFee)
                .findFirst()
                .orElse(0);
    }
}

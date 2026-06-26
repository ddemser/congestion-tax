package com.congestiontax.service;

import com.congestiontax.dto.TaxCalculationRequest;
import com.congestiontax.dto.TaxCalculationResponse;
import com.congestiontax.dto.TaxCalculationResponse.DailyBreakdown;
import com.congestiontax.dto.TaxCalculationResponse.PassageEntry;
import com.congestiontax.model.CityRules;
import com.congestiontax.model.TaxRules;
import com.congestiontax.model.VehicleType;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CongestionTaxService {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TaxRules taxRules;

    public CongestionTaxService(TaxRules taxRules) {
        this.taxRules = taxRules;
    }

    public List<CityRules> getAllCities() {
        return taxRules.getCities();
    }

    public TaxCalculationResponse calculate(TaxCalculationRequest request) {
        CityRules city = findCity(request.getCity());
        VehicleType vehicleType = parseVehicleType(request.getVehicleType());

        List<LocalDateTime> timestamps = request.getTimestamps().stream()
                .map(ts -> LocalDateTime.parse(ts.trim(), TIMESTAMP_FORMAT))
                .collect(Collectors.toList());

        TaxCalculationResponse response = new TaxCalculationResponse();
        response.setVehicleType(vehicleType.name());
        response.setCity(city.getName());
        response.setCurrency(city.getCurrency());

        if (city.isVehicleTypeExempt(vehicleType)) {
            response.setTotalFee(0);
            response.setDailyBreakdowns(buildExemptBreakdowns(timestamps));
            return response;
        }

        Map<LocalDate, List<LocalDateTime>> byDate = timestamps.stream()
                .collect(Collectors.groupingBy(LocalDateTime::toLocalDate,
                         TreeMap::new, Collectors.toList()));

        int totalFee = 0;
        List<DailyBreakdown> breakdowns = new ArrayList<>();

        for (Map.Entry<LocalDate, List<LocalDateTime>> entry : byDate.entrySet()) {
            LocalDate date = entry.getKey();
            List<LocalDateTime> dayPassages = entry.getValue();

            DailyBreakdown breakdown = new DailyBreakdown();
            breakdown.setDate(date.toString());

            if (isTaxExemptDay(date, city)) {
                breakdown.setTaxExempt(true);
                breakdown.setDailyFee(0);
                breakdown.setPassages(buildPassageEntries(dayPassages, city, true));
            } else {
                breakdown.setTaxExempt(false);
                List<PassageEntry> passages = applyChargeRules(dayPassages, city);
                int dailyFee = passages.stream().mapToInt(PassageEntry::getChargedFee).sum();
                dailyFee = Math.min(dailyFee, city.getMaxDailyFee());
                breakdown.setDailyFee(dailyFee);
                breakdown.setPassages(passages);
                totalFee += dailyFee;
            }

            breakdowns.add(breakdown);
        }

        response.setTotalFee(totalFee);
        response.setDailyBreakdowns(breakdowns);
        return response;
    }

    /**
     * Applies the single-charge rule: within a configurable window (per city) starting at
     * the first passage in that window, only the highest fee is charged.
     * If singleChargeWindowMinutes == 0, every passage is charged individually.
     */
    private List<PassageEntry> applyChargeRules(List<LocalDateTime> passages, CityRules city) {
        List<LocalDateTime> sorted = passages.stream().sorted().collect(Collectors.toList());

        // Map from timestamp -> calculated fee (for display)
        Map<LocalDateTime, Integer> feeMap = new LinkedHashMap<>();
        for (LocalDateTime ts : sorted) {
            feeMap.put(ts, city.getFeeForTime(ts.toLocalTime()));
        }

        int windowMinutes = city.getSingleChargeWindowMinutes();

        // If no single-charge rule, every passage is charged
        if (windowMinutes <= 0) {
            List<PassageEntry> result = new ArrayList<>();
            for (LocalDateTime ts : sorted) {
                PassageEntry entry = new PassageEntry();
                entry.setTimestamp(ts.format(TIMESTAMP_FORMAT));
                int fee = feeMap.get(ts);
                entry.setCalculatedFee(fee);
                entry.setChargedFee(fee);
                result.add(entry);
            }
            return result;
        }

        // Single charge rule: track which timestamps are "the charged one" in their window
        Map<LocalDateTime, Integer> chargedMap = new LinkedHashMap<>();
        for (LocalDateTime ts : sorted) {
            chargedMap.put(ts, 0);
        }

        LocalDateTime windowStart = sorted.get(0);
        int maxFeeInWindow = feeMap.get(windowStart);
        LocalDateTime maxFeeTs = windowStart;

        for (int i = 1; i < sorted.size(); i++) {
            LocalDateTime current = sorted.get(i);
            long minutesDiff = ChronoUnit.MINUTES.between(windowStart, current);

            if (minutesDiff < windowMinutes) {
                int currentFee = feeMap.get(current);
                if (currentFee > maxFeeInWindow) {
                    maxFeeInWindow = currentFee;
                    maxFeeTs = current;
                }
            } else {
                chargedMap.put(maxFeeTs, maxFeeInWindow);
                windowStart = current;
                maxFeeInWindow = feeMap.get(current);
                maxFeeTs = current;
            }
        }
        chargedMap.put(maxFeeTs, maxFeeInWindow);

        List<PassageEntry> result = new ArrayList<>();
        for (LocalDateTime ts : sorted) {
            PassageEntry entry = new PassageEntry();
            entry.setTimestamp(ts.format(TIMESTAMP_FORMAT));
            entry.setCalculatedFee(feeMap.get(ts));
            entry.setChargedFee(chargedMap.get(ts));
            result.add(entry);
        }
        return result;
    }

    private boolean isTaxExemptDay(LocalDate date, CityRules city) {
        DayOfWeek dow = date.getDayOfWeek();
        if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) return true;
        if (city.isMonthExempt(date.getMonthValue())) return true;
        return city.isDateExempt(date);
    }

    private List<DailyBreakdown> buildExemptBreakdowns(List<LocalDateTime> timestamps) {
        return timestamps.stream()
                .collect(Collectors.groupingBy(LocalDateTime::toLocalDate, TreeMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(e -> {
                    DailyBreakdown b = new DailyBreakdown();
                    b.setDate(e.getKey().toString());
                    b.setTaxExempt(true);
                    b.setDailyFee(0);
                    b.setPassages(buildPassageEntries(e.getValue(), null, true));
                    return b;
                })
                .collect(Collectors.toList());
    }

    private List<PassageEntry> buildPassageEntries(List<LocalDateTime> passages,
                                                    CityRules city, boolean exempt) {
        return passages.stream()
                .sorted()
                .map(ts -> {
                    PassageEntry e = new PassageEntry();
                    e.setTimestamp(ts.format(TIMESTAMP_FORMAT));
                    e.setCalculatedFee(exempt || city == null ? 0 : city.getFeeForTime(ts.toLocalTime()));
                    e.setChargedFee(0);
                    return e;
                })
                .collect(Collectors.toList());
    }

    private CityRules findCity(String cityName) {
        return taxRules.getCities().stream()
                .filter(c -> c.getName().equalsIgnoreCase(cityName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "City not found: '" + cityName + "'. Available cities: " +
                        taxRules.getCities().stream()
                                .map(CityRules::getName)
                                .collect(Collectors.joining(", "))
                ));
    }

    private VehicleType parseVehicleType(String raw) {
        try {
            return VehicleType.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unknown vehicle type '" + raw + "'. Valid values: " +
                    Arrays.toString(VehicleType.values()));
        }
    }
}

package com.congestiontax.service;

import com.congestiontax.dto.TaxCalculationRequest;
import com.congestiontax.dto.TaxCalculationResponse;
import com.congestiontax.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the calculation logic using the post-it dates from the assignment.
 * These tests build CityRules in-memory so no Spring context is needed.
 */
class CongestionTaxServiceTest {

    private CongestionTaxService service;

    @BeforeEach
    void setUp() {
        TaxRules rules = new TaxRules();
        rules.setCities(List.of(gothenburgRules()));
        service = new CongestionTaxService(rules);
    }

    @Test
    void postItDates_carShouldPayCorrectTotal() {
        TaxCalculationRequest req = request("CAR", "Gothenburg", List.of(
                "2013-01-14 21:00:00",
                "2013-01-15 21:00:00",
                "2013-02-07 06:23:27",
                "2013-02-07 15:27:00",
                "2013-02-08 06:27:00",
                "2013-02-08 06:20:27",
                "2013-02-08 14:35:00",
                "2013-02-08 15:29:00",
                "2013-02-08 15:47:00",
                "2013-02-08 16:01:00",
                "2013-02-08 16:48:00",
                "2013-02-08 17:49:00",
                "2013-02-08 18:29:00",
                "2013-02-08 18:35:00",
                "2013-03-26 14:25:00",
                "2013-03-28 14:07:27"
        ));

        TaxCalculationResponse resp = service.calculate(req);

        // 2013-01-14: 21:00 → 0 SEK (no fee slot)
        // 2013-01-15: 21:00 → 0 SEK
        // 2013-02-07: 06:23 (8) + 15:27 (13) = 21 SEK  [no 60-min overlap]
        // 2013-02-08: 8+13+18+18+13 = 70 → capped at 60 SEK
        // 2013-03-26: 14:25 → 8 SEK
        // 2013-03-28: exempt (day before Good Friday) → 0 SEK
        // Total = 0 + 0 + 21 + 60 + 8 + 0 = 89 SEK
        assertEquals(89, resp.getTotalFee());
    }

    @Test
    void motorcycleShouldPayNothing() {
        TaxCalculationRequest req = request("MOTORCYCLE", "Gothenburg", List.of(
                "2013-02-07 06:23:27",
                "2013-02-07 15:27:00"
        ));
        assertEquals(0, service.calculate(req).getTotalFee());
    }

    @Test
    void singleChargeRule_highestFeeWithin60Minutes() {
        // 07:00 (18 SEK) and 07:30 (18 SEK) within 60 min → charge 18 once
        TaxCalculationRequest req = request("CAR", "Gothenburg", List.of(
                "2013-02-07 07:00:00",
                "2013-02-07 07:30:00"
        ));
        assertEquals(18, service.calculate(req).getTotalFee());
    }

    @Test
    void singleChargeRule_pickHighestInWindow() {
        // 06:30 (13 SEK) then 07:15 (18 SEK): 45 min apart → same window → charge max = 18
        TaxCalculationRequest req = request("CAR", "Gothenburg", List.of(
                "2013-02-07 06:30:00",
                "2013-02-07 07:15:00"
        ));
        assertEquals(18, service.calculate(req).getTotalFee());
    }

    @Test
    void weekendShouldBeExempt() {
        // 2013-02-09 is a Saturday
        TaxCalculationRequest req = request("CAR", "Gothenburg", List.of(
                "2013-02-09 07:30:00"
        ));
        assertEquals(0, service.calculate(req).getTotalFee());
    }

    @Test
    void julyShouldBeExempt() {
        TaxCalculationRequest req = request("CAR", "Gothenburg", List.of(
                "2013-07-15 07:30:00"
        ));
        assertEquals(0, service.calculate(req).getTotalFee());
    }

    @Test
    void dailyCapAt60() {
        // 8 passages at 18 SEK each would be 144 → capped at 60
        TaxCalculationRequest req = request("CAR", "Gothenburg", List.of(
                "2013-02-07 07:00:00",
                "2013-02-07 09:00:00",
                "2013-02-07 11:00:00",
                "2013-02-07 13:00:00",
                "2013-02-07 15:30:00",
                "2013-02-07 17:30:00"
        ));
        TaxCalculationResponse resp = service.calculate(req);
        assertEquals(60, resp.getTotalFee());
    }

    // -------------------------------------------------------------------------

    private TaxCalculationRequest request(String vehicleType, String city, List<String> timestamps) {
        TaxCalculationRequest r = new TaxCalculationRequest();
        r.setVehicleType(vehicleType);
        r.setCity(city);
        r.setTimestamps(timestamps);
        return r;
    }

    private CityRules gothenburgRules() {
        CityRules city = new CityRules();
        city.setId(1L);
        city.setName("Gothenburg");
        city.setCurrency("SEK");
        city.setMaxDailyFee(60);
        city.setExemptVehicleTypes(List.of("EMERGENCY", "BUS", "DIPLOMAT", "MOTORCYCLE", "MILITARY", "FOREIGN"));
        city.setExemptMonths(List.of(7));
        city.setTaxTimeSlots(List.of(
                slot("06:00", "06:30", 8),
                slot("06:30", "07:00", 13),
                slot("07:00", "08:00", 18),
                slot("08:00", "08:30", 13),
                slot("08:30", "15:00", 8),
                slot("15:00", "15:30", 13),
                slot("15:30", "17:00", 18),
                slot("17:00", "18:00", 13),
                slot("18:00", "18:30", 8)
        ));
        city.setExemptDates(List.of(
                exemptDate("2013-01-01"), exemptDate("2013-01-05"), exemptDate("2013-01-06"),
                exemptDate("2013-03-28"), exemptDate("2013-03-29"), exemptDate("2013-03-30"),
                exemptDate("2013-03-31"), exemptDate("2013-04-01"),
                exemptDate("2013-04-30"), exemptDate("2013-05-01"),
                exemptDate("2013-05-08"), exemptDate("2013-05-09"),
                exemptDate("2013-05-18"), exemptDate("2013-05-19"),
                exemptDate("2013-06-05"), exemptDate("2013-06-06"),
                exemptDate("2013-06-21"), exemptDate("2013-06-22"),
                exemptDate("2013-11-01"), exemptDate("2013-11-02"),
                exemptDate("2013-12-24"), exemptDate("2013-12-25"),
                exemptDate("2013-12-26"), exemptDate("2013-12-31")
        ));
        return city;
    }

    private TaxTimeSlot slot(String start, String end, int fee) {
        TaxTimeSlot s = new TaxTimeSlot();
        s.setStartTime(LocalTime.parse(start));
        s.setEndTime(LocalTime.parse(end));
        s.setFee(fee);
        return s;
    }

    private ExemptDate exemptDate(String date) {
        ExemptDate ed = new ExemptDate();
        ed.setDate(LocalDate.parse(date));
        return ed;
    }
}

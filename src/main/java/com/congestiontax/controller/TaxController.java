package com.congestiontax.controller;

import com.congestiontax.dto.TaxCalculationRequest;
import com.congestiontax.dto.TaxCalculationResponse;
import com.congestiontax.model.CityRules;
import com.congestiontax.service.CongestionTaxService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Congestion Tax", description = "Congestion tax calculation API")
public class TaxController {

    private final CongestionTaxService taxService;

    public TaxController(CongestionTaxService taxService) {
        this.taxService = taxService;
    }

    @PostMapping("/tax/calculate")
    @Operation(
        summary = "Calculate congestion tax",
        description = "Calculates the total congestion tax for a vehicle given a list of passage timestamps. " +
                      "Applies the single-charge rule (highest fee within a 60-minute window) and daily cap."
    )
    public ResponseEntity<TaxCalculationResponse> calculate(@Valid @RequestBody TaxCalculationRequest request) {
        return ResponseEntity.ok(taxService.calculate(request));
    }

    @GetMapping("/cities")
    @Operation(summary = "List all configured cities", description = "Returns the tax rules for all cities loaded from the external config file.")
    public ResponseEntity<List<CityRules>> getCities() {
        return ResponseEntity.ok(taxService.getAllCities());
    }
}

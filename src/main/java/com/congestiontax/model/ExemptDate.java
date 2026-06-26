package com.congestiontax.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public class ExemptDate {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    private String description;

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}

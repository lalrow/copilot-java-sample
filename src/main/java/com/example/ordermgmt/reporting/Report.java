package com.example.ordermgmt.reporting;

import java.time.LocalDate;
import java.util.Objects;

public record Report(
        ReportType type,
        LocalDate generatedFor,
        String payload
) {
    public Report {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(generatedFor, "generatedFor must not be null");
        Objects.requireNonNull(payload, "payload must not be null");
    }
}

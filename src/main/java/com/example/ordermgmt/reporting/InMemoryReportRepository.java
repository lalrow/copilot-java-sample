package com.example.ordermgmt.reporting;

import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
class InMemoryReportRepository implements ReportRepository {

    private final List<Report> reports = new ArrayList<>();

    @Override
    public List<Report> findByType(ReportType type) {
        return reports.stream()
                .filter(r -> r.type() == type)
                .toList();
    }

    @Override
    public List<Report> findByTypeAndDate(ReportType type, LocalDate date) {
        return reports.stream()
                .filter(r -> r.type() == type && r.generatedFor().equals(date))
                .toList();
    }
}

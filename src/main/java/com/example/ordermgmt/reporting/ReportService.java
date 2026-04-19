package com.example.ordermgmt.reporting;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);

    private final ReportRepository reportRepository;

    public ReportService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public List<Report> generateReport(ReportType type) {
        Objects.requireNonNull(type, "type must not be null");
        log.info("Generating report for type={}", type);
        return reportRepository.findByType(type);
    }

    public List<Report> generateReportForDate(ReportType type, LocalDate date) {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(date, "date must not be null");
        return reportRepository.findByTypeAndDate(type, date);
    }
}

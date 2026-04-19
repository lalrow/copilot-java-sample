package com.example.ordermgmt.reporting;

import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReportRepository {

    List<Report> findByType(ReportType type);

    List<Report> findByTypeAndDate(ReportType type, LocalDate date);
}

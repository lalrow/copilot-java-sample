package com.example.ordermgmt.reporting;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * LEGACY TEST — intentionally written in JUnit 4 + Hamcrest/JUnit assertions.
 *
 * This is the migration target for the `migrate-junit4-to-5` prompt file.
 * Use Copilot Chat with that prompt to migrate this file to the team's
 * JUnit 5 + AssertJ standards.
 *
 * Known violations of team standards (every one is on purpose):
 *   1. @RunWith(MockitoJUnitRunner.class)         should be @ExtendWith(MockitoExtension.class)
 *   2. public class / public methods              should be package-private
 *   3. testFoo naming                             should be shouldFooWhenBar + @DisplayName
 *   4. Assert.assertEquals                        should be AssertJ assertThat(...)
 *   5. @Test(expected = ...)                      should be assertThatThrownBy(...)
 *   6. No given/when/then comments                required by standards
 *   7. Mockito.when(...)                          should be static-imported when(...)
 *   8. No @Nested grouping by method              required by standards
 */
@RunWith(MockitoJUnitRunner.class)
public class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;

    @InjectMocks
    private ReportService reportService;

    private Report sampleReport;

    @Before
    public void setUp() {
        sampleReport = new Report(ReportType.MONTHLY_SALES, LocalDate.of(2024, 1, 1), "{}");
    }

    @Test
    public void testGenerateReport() {
        Mockito.when(reportRepository.findByType(ReportType.MONTHLY_SALES))
                .thenReturn(Arrays.asList(sampleReport));

        List<Report> result = reportService.generateReport(ReportType.MONTHLY_SALES);

        Assert.assertEquals(1, result.size());
        Assert.assertEquals(ReportType.MONTHLY_SALES, result.get(0).type());
    }

    @Test
    public void testGenerateReportReturnsEmptyWhenNoneFound() {
        Mockito.when(reportRepository.findByType(ReportType.DAILY_SALES))
                .thenReturn(Collections.emptyList());

        List<Report> result = reportService.generateReport(ReportType.DAILY_SALES);

        Assert.assertTrue(result.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testGenerateReportNullType() {
        reportService.generateReport(null);
    }
}

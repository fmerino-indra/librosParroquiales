package org.fmm.librosparroquiales.common.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.fmm.librosparroquiales.common.model.BaptismRequest;
import org.fmm.librosparroquiales.common.testconfig.LibrosParroquialesCommonTestApplication;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = LibrosParroquialesCommonTestApplication.class)
@Tag("old-integration")
class LibrosParroquialesServicesTests {

    @Autowired
    private BaptismRequestService baptismRequestService;

    @Test
    void missingReportResourceFailsWithoutDatabaseFixtureOrFileOutput() {
        String missingReport = "/reports/missing-test-report.jrxml";
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> baptismRequestService.exportToPdf(missingReport, Map.of(), new BaptismRequest()));

        assertTrue(exception.getMessage().contains(missingReport));
    }
}

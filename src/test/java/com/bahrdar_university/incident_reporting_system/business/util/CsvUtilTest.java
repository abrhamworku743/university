package com.bahrdar_university.incident_reporting_system.business.util;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CsvUtilTest {

    @Test
    void rowEscapesQuotesNullsAndNeutralizesFormulaPrefixes() {
        String row = CsvUtil.row(Arrays.asList(
                "INC-000001",
                "He said \"hello\"",
                null,
                "=CMD|'/C calc'!A0",
                "+1+1",
                "-2+3",
                "@SUM(A1:A2)",
                "\t=1"
        ));

        assertThat(row).isEqualTo(
                "\"INC-000001\",\"He said \"\"hello\"\"\",\"\",\"'=CMD|'/C calc'!A0\",\"'+1+1\",\"'-2+3\",\"'@SUM(A1:A2)\",\"'\t=1\"\r\n"
        );
    }

    @Test
    void rowLeavesNormalDatesAndTextUntouched() {
        String row = CsvUtil.row(List.of("2026-12-05 04:00", "Main Gate, Building 2"));
        assertThat(row).isEqualTo("\"2026-12-05 04:00\",\"Main Gate, Building 2\"\r\n");
    }
}

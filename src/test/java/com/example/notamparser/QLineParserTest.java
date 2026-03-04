package com.example.notamparser;

import com.example.notamparser.model.QLine;
import com.example.notamparser.service.QLineParser;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class QLineParserTest {

    private final QLineParser parser = new QLineParser();

    @Test
    void parsesSwissRunwayClosureNotam() {
        String raw = """
                (A0042/24 NOTAMN
                Q) LSAS/QFRLC/IV/NBO/A/000/999/4722N00832E005
                A) LSZH
                B) 2401150600
                C) 2401150800
                E) RWY 16/34 CLSD DUE MAINT)
                """;

        Optional<QLine> result = parser.parse(raw);

        assertThat(result).isPresent();
        QLine q = result.get();
        assertThat(q.getFir()).isEqualTo("LSAS");
        assertThat(q.getQCode()).isEqualTo("QFRLC");
        assertThat(q.getSubject()).contains("Runway");
        assertThat(q.getCondition()).contains("Closed");
        assertThat(q.getTraffic()).isEqualTo("IV");
        assertThat(q.getScope()).isEqualTo("A");
        assertThat(q.getLowerFl()).isEqualTo(0);
        assertThat(q.getUpperFl()).isEqualTo(999);
    }

    @Test
    void parsesTaxiwayNotam() {
        String raw = "Q) EGTT/QMXLC/IV/NBO/A/000/999/5130N00007W005";
        Optional<QLine> result = parser.parse(raw);

        assertThat(result).isPresent();
        assertThat(result.get().getSubject()).contains("Taxiway");
    }

    @Test
    void returnsEmptyForNullInput() {
        assertThat(parser.parse(null)).isEmpty();
    }

    @Test
    void returnsEmptyWhenNoQLine() {
        assertThat(parser.parse("This is not a NOTAM")).isEmpty();
    }
}

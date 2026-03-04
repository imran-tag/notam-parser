package com.example.notamparser.service;

import com.example.notamparser.client.FaaNotamClient;
import com.example.notamparser.dto.FaaNotamItem;
import com.example.notamparser.model.Notam;
import com.example.notamparser.model.NotamType;
import com.example.notamparser.model.QLine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Core business logic: fetches raw NOTAMs from the FAA API, parses them
 * into structured {@link Notam} objects, and optionally filters the result.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotamService {

    private final FaaNotamClient faaNotamClient;
    private final QLineParser qLineParser;

    /**
     * Pattern to extract the NOTAM number from the opening line.
     * Matches formats like "A0042/24", "C3217/23", "NOTAM A0001/24".
     */
    private static final Pattern NUMBER_PATTERN =
            Pattern.compile("\\b([A-Z]\\d{4}/\\d{2})\\b");

    /**
     * Pattern to extract the E-field (plain-language body).
     * The E-field runs from "E)" to the next field identifier or end of text.
     */
    private static final Pattern E_FIELD_PATTERN =
            Pattern.compile("E\\)\\s*(.+?)(?=\\s*[A-Z]\\)|$)", Pattern.DOTALL);

    // ─────────────────────────────────────────────────────────────────────

    /**
     * Retrieve and parse all active NOTAMs for an ICAO location.
     *
     * @param icaoCode 4-letter ICAO code, e.g. "LSZH"
     * @return list of parsed {@link Notam} objects, sorted by NOTAM number
     */
    public List<Notam> getNotams(String icaoCode) {
        List<FaaNotamItem> raw = faaNotamClient.fetchNotams(icaoCode);
        return raw.stream()
                .map(this::toNotam)
                .sorted((a, b) -> nullSafeCompare(a.getNumber(), b.getNumber()))
                .toList();
    }

    /**
     * Retrieve NOTAMs filtered by Q-code subject letters (first 2 letters
     * after the leading Q).  For example, subject="FR" returns runway NOTAMs.
     *
     * @param icaoCode 4-letter ICAO code
     * @param subject  2-letter Q-code subject, e.g. "FR", "MX", "FL"
     * @return filtered list
     */
    public List<Notam> getNotamsBySubject(String icaoCode, String subject) {
        return getNotams(icaoCode).stream()
                .filter(n -> n.getQLine() != null &&
                        n.getQLine().getQCode().regionMatches(
                                true, 1, subject, 0, 2))
                .toList();
    }

    // ── Mapping ───────────────────────────────────────────────────────────

    private Notam toNotam(FaaNotamItem item) {
        String raw = item.getIcaoMessage();

        Optional<QLine> qLine = qLineParser.parse(raw);
        String body = extractEField(raw)
                .or(() -> Optional.ofNullable(item.getTraditionalMessage()))
                .orElse("");

        return Notam.builder()
                .number(extractNumber(raw).orElse(item.getId()))
                .type(NotamType.fromCode(item.getType()))
                .location(item.getLocation())
                .effectiveStart(item.getEffectiveStart())
                .effectiveEnd(item.getEffectiveEnd())
                .qLine(qLine.orElse(null))
                .body(body.trim())
                .rawText(raw)
                .build();
    }

    private Optional<String> extractNumber(String text) {
        if (text == null) return Optional.empty();
        Matcher m = NUMBER_PATTERN.matcher(text);
        return m.find() ? Optional.of(m.group(1)) : Optional.empty();
    }

    private Optional<String> extractEField(String text) {
        if (text == null) return Optional.empty();
        Matcher m = E_FIELD_PATTERN.matcher(text);
        return m.find() ? Optional.of(m.group(1).trim()) : Optional.empty();
    }

    private int nullSafeCompare(String a, String b) {
        if (a == null && b == null) return 0;
        if (a == null) return 1;
        if (b == null) return -1;
        return a.compareTo(b);
    }
}

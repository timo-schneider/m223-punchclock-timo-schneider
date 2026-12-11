package ch.zli.m223.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import ch.zli.m223.model.Entry;
import ch.zli.m223.service.TimeSummaryService;

public class TimeSummaryServiceTest {
  @Test
  void calculateSummaryPerDay_sumsEntriesPerDay_splitsOvernightEntries_andSkipsOpenEntries() {
    var service = new TimeSummaryService();

    List<Entry> entries = List.of(
        toEntry(LocalDateTime.of(2026, 1, 5, 8, 30), LocalDateTime.of(2026, 1, 5, 12, 0)),
        toEntry(LocalDateTime.of(2026, 1, 5, 13, 0), LocalDateTime.of(2026, 1, 5, 17, 15)),
        toEntry(LocalDateTime.of(2026, 1, 6, 22, 0), LocalDateTime.of(2026, 1, 7, 2, 0)),
        toEntry(LocalDateTime.of(2026, 1, 8, 9, 0), null));

    Map<String, String> result = service.calculateSummaryPerDay(entries);

    assertEquals(
        Map.of(
            "2026-01-05", "07:45:00",
            "2026-01-06", "02:00:00",
            "2026-01-07", "02:00:00"),
        result);
  }

  @Test
  void calculateSummaryPerDay_withNoEntries_returnsEmptyMap() {
    var service = new TimeSummaryService();

    Map<String, String> result = service.calculateSummaryPerDay(List.of());

    assertEquals(Map.of(), result);
  }

  @Test
  void calculateSummaryPerDay_withOnlyOpenEntries_returnsEmptyMap() {
    var service = new TimeSummaryService();

    List<Entry> entries = List.of(
        toEntry(LocalDateTime.of(2026, 1, 5, 8, 30), null),
        toEntry(null, LocalDateTime.of(2026, 1, 5, 12, 0)));

    Map<String, String> result = service.calculateSummaryPerDay(entries);

    assertEquals(Map.of(), result);
  }

  @Test
  void calculateSummaryPerDay_whenCheckOutIsBeforeCheckIn_ignoresEntry() {
    var service = new TimeSummaryService();

    List<Entry> entries = List.of(
        toEntry(LocalDateTime.of(2026, 1, 5, 12, 0), LocalDateTime.of(2026, 1, 5, 8, 0)));

    Map<String, String> result = service.calculateSummaryPerDay(entries);

    assertEquals(Map.of(), result);
  }

  @Test
  void calculateSummaryPerDay_whenCheckInEqualsCheckOut_returnsEmptyMap() {
    var service = new TimeSummaryService();

    List<Entry> entries = List.of(
        toEntry(LocalDateTime.of(2026, 1, 5, 8, 0), LocalDateTime.of(2026, 1, 5, 8, 0)));

    Map<String, String> result = service.calculateSummaryPerDay(entries);

    assertEquals(Map.of(), result);
  }

  @Test
  void calculateSummaryPerDay_formatsSecondsPrecisely() {
    var service = new TimeSummaryService();

    List<Entry> entries = List.of(
        toEntry(LocalDateTime.of(2026, 1, 5, 10, 0, 0), LocalDateTime.of(2026, 1, 5, 10, 0, 1)));

    Map<String, String> result = service.calculateSummaryPerDay(entries);

    assertEquals(Map.of("2026-01-05", "00:00:01"), result);
  }

  @Test
  void calculateSummaryPerDay_entrySpanningMultipleMidnights_splitsIntoEachDay() {
    var service = new TimeSummaryService();

    List<Entry> entries = List.of(
        toEntry(LocalDateTime.of(2026, 1, 5, 22, 0), LocalDateTime.of(2026, 1, 7, 10, 0)));

    Map<String, String> result = service.calculateSummaryPerDay(entries);

    assertEquals(
        Map.of(
            "2026-01-05", "02:00:00",
            "2026-01-06", "24:00:00",
            "2026-01-07", "10:00:00"),
        result);
  }

  private Entry toEntry(LocalDateTime checkIn, LocalDateTime checkOut) {
    Entry entry = new Entry();
    entry.setCheckIn(checkIn);
    entry.setCheckOut(checkOut);
    return entry;
  }
}

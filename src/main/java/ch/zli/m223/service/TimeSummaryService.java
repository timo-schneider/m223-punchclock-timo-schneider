package ch.zli.m223.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import ch.zli.m223.model.Entry;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TimeSummaryService {
  public Map<String, String> calculateSummaryPerDay(List<Entry> entries) {
    Map<LocalDate, Duration> totals = new TreeMap<>();

    for (Entry entry : entries) {
      if (entry.getCheckIn() == null || entry.getCheckOut() == null) {
        continue;
      }

      LocalDateTime start = entry.getCheckIn();
      LocalDateTime end = entry.getCheckOut();
      while (start.isBefore(end)) {
        LocalDate day = start.toLocalDate();
        LocalDateTime nextMidnight = day.plusDays(1).atStartOfDay();
        LocalDateTime segmentEnd = end.isBefore(nextMidnight) ? end : nextMidnight;
        Duration segment = Duration.between(start, segmentEnd);
        totals.put(day, totals.getOrDefault(day, Duration.ZERO).plus(segment));
        start = segmentEnd;
      }
    }

    Map<String, String> summary = new TreeMap<>();
    totals.forEach((day, duration) -> {
      long seconds = duration.toSeconds();
      summary.put(
          day.toString(),
          String.format("%02d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60));
    });
    return summary;
  }
}

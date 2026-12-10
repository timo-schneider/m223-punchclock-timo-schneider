package ch.zli.m223.dto;

import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public class DurationEntryDto {
  private final Map<String, String> entries;

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public DurationEntryDto(Map<String, String> entries) {
    this.entries = new LinkedHashMap<>(entries);
  }

  @JsonValue
  public Map<String, String> getEntries() {
    return entries;
  }
}

package ch.zli.m223.controller;

import java.util.Map;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import ch.zli.m223.dto.DurationEntryDto;
import ch.zli.m223.service.EntryService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/statistics")
@Tag(name = "Statistics", description = "Statistics of the app")
public class StatisticsController {
  @Inject
  EntryService entryService;

  @GET
  @Path("/dailyHours")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(summary = "Daily worked hours", description = "Returns a list of all the hours worked by day.")
  public DurationEntryDto getDailyHours() {
    return toDto(entryService.getTimeSummaries());
  }

  private DurationEntryDto toDto(Map<String, String> summaries) {
    return new DurationEntryDto(summaries);
  }
}

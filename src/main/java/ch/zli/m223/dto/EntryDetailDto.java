package ch.zli.m223.dto;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public class EntryDetailDto {
  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  @Schema(readOnly = true)
  private Long id;

  @NotNull(message = "Checkin is requried")
  private LocalDateTime checkIn;

  @NotNull(message = "Check out is requred")
  private LocalDateTime checkOut;

  private CategoryDto category;

  private Set<TagDto> tags = new LinkedHashSet<>();

  @JsonIgnore
  @AssertTrue(message = "Check in must be before check out")
  public boolean isCheckInBeforeCheckOut() {
    if (checkIn == null || checkOut == null) {
      return true;
    }
    return checkIn.isBefore(checkOut);
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public LocalDateTime getCheckIn() {
    return checkIn;
  }

  public void setCheckIn(LocalDateTime checkIn) {
    this.checkIn = checkIn;
  }

  public LocalDateTime getCheckOut() {
    return checkOut;
  }

  public void setCheckOut(LocalDateTime checkOut) {
    this.checkOut = checkOut;
  }

  public CategoryDto getCategory() {
    return category;
  }

  public void setCategory(CategoryDto category) {
    this.category = category;
  }

  public Set<TagDto> getTags() {
    return tags;
  }

  public void setTags(Set<TagDto> tags) {
    this.tags = tags;
  }
}

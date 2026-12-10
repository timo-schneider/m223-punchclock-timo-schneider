package ch.zli.m223.dto;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public class EntryDto {
  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  @Schema(readOnly = true)
  private Long id;

  @NotNull(message = "Checkin is requried")
  private LocalDateTime checkIn;

  @NotNull(message = "Check out is requred")
  private LocalDateTime checkOut;

  private Long categoryId;

  private Set<Long> tagIds = new LinkedHashSet<>();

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

  public Long getCategoryId() {
    return categoryId;
  }

  public void setCategoryId(Long categoryId) {
    this.categoryId = categoryId;
  }

  public Set<Long> getTagIds() {
    return tagIds;
  }

  public void setTagIds(Set<Long> tagIds) {
    this.tagIds = tagIds;
  }
}

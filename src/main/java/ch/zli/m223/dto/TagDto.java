package ch.zli.m223.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

public class TagDto {
  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  @Schema(readOnly = true)
  private Long id;

  @NotBlank(message = "Tag name is required")
  private String tagName;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getTagName() {
    return tagName;
  }

  public void setTagName(String tagName) {
    this.tagName = tagName;
  }
}

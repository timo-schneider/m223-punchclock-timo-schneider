package ch.zli.m223.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

public class CategoryDto {
  @JsonProperty(access = JsonProperty.Access.READ_ONLY)
  @Schema(readOnly = true)
  private Long id;

  @NotBlank(message = "Category name is required")
  private String categoryName;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getCategoryName() {
    return categoryName;
  }

  public void setCategoryName(String categoryName) {
    this.categoryName = categoryName;
  }
}

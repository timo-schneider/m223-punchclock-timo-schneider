package ch.zli.m223.dto;

import jakarta.validation.constraints.NotBlank;

public class RefreshTokenDto {
  @NotBlank(message = "Refresh token is required")
  private String refreshToken;

  public String getRefreshToken() {
    return refreshToken;
  }

  public void setRefreshToken(String refreshToken) {
    this.refreshToken = refreshToken;
  }
}

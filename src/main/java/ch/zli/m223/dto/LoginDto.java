package ch.zli.m223.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

public class LoginDto {
  @NotBlank(message = "Email is required")
  @Email(message = "Email must be a valid address")
  @Schema(defaultValue = "test@example.com")
  private String email;

  @NotBlank(message = "Password is required")
  @Schema(defaultValue = "Test1234")
  private String password;

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}

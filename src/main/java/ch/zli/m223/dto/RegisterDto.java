package ch.zli.m223.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

public class RegisterDto {
  @NotBlank(message = "First name is required")
  @Schema(defaultValue = "Test")
  private String firstName;

  @NotBlank(message = "Last name is required")
  @Schema(defaultValue = "Test")
  private String lastName;

  @NotBlank(message = "Email is required")
  @Email(message = "Email must be a valid address")
  @Schema(defaultValue = "test@example.com")
  private String email;

  @NotBlank(message = "Password is required")
  @Size(min = 8, message = "Password must be at least 8 characters long")
  @Schema(defaultValue = "Test1234")
  private String password;

  public String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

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

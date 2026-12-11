package ch.zli.m223.controller;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.eclipse.microprofile.jwt.JsonWebToken;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import ch.zli.m223.dto.AuthResponseDto;
import ch.zli.m223.dto.LoginDto;
import ch.zli.m223.dto.RefreshTokenDto;
import ch.zli.m223.dto.RegisterDto;
import ch.zli.m223.dto.UserDto;
import ch.zli.m223.model.ApplicationUser;
import ch.zli.m223.service.AuthService;

@Path("/auth")
@Tag(name = "Authentication", description = "The endpoints managing authentication")
public class AuthController {

  @Inject
  AuthService authService;

  @Inject
  JsonWebToken jwt;

  @GET
  @Path("/me")
  @Produces(MediaType.APPLICATION_JSON)
  @RolesAllowed({"StandartUser", "Admin"})
  @Operation(summary = "Get current user info.", description = "Get the information of the current authenticated user.")
  public UserDto me() {
    ApplicationUser user = authService.findById(Long.valueOf(jwt.getSubject()));
    return toUserDto(user);
  }

  @POST
  @Path("/refresh")
  @Produces(MediaType.APPLICATION_JSON)
  @Consumes(MediaType.APPLICATION_JSON)
  @Operation(summary = "Refresh tokens.", description = "Exchanges a valid refresh token for a new access and refresh token.")
  public AuthResponseDto refresh(@Valid RefreshTokenDto dto) {
    ApplicationUser user = authService.refresh(dto.getRefreshToken());
    return toDto(user);
  }

  @POST
  @Path("/register")
  @Produces(MediaType.APPLICATION_JSON)
  @Consumes(MediaType.APPLICATION_JSON)
  @Operation(summary = "Register a user.", description = "Creates a new user, returns an access and a refresh JWT.")
  public AuthResponseDto register(@Valid RegisterDto dto) {
    ApplicationUser user = authService.register(toEntity(dto), dto.getPassword());
    return toDto(user);
  }

  @POST
  @Path("/login")
  @Produces(MediaType.APPLICATION_JSON)
  @Consumes(MediaType.APPLICATION_JSON)
  @Operation(summary = "Log in.", description = "Returns an access and a refresh JWT for valid credentials.")
  public AuthResponseDto login(@Valid LoginDto dto) {
    ApplicationUser user = authService.authenticate(dto.getEmail(), dto.getPassword());
    return toDto(user);
  }

  private ApplicationUser toEntity(RegisterDto dto) {
    ApplicationUser user = new ApplicationUser();
    user.setFirstName(dto.getFirstName());
    user.setLastName(dto.getLastName());
    user.setEmail(dto.getEmail());
    return user;
  }

  private UserDto toUserDto(ApplicationUser user) {
    UserDto dto = new UserDto();
    dto.setId(user.getId());
    dto.setFirstName(user.getFirstName());
    dto.setLastName(user.getLastName());
    dto.setEmail(user.getEmail());
    dto.setRole(user.getRole());
    return dto;
  }

  private AuthResponseDto toDto(ApplicationUser user) {
    AuthResponseDto authResponseDto = new AuthResponseDto();
    authResponseDto.setAccessToken(authService.generateAccessToken(user));
    authResponseDto.setRefreshToken(authService.generateRefreshToken(user));
    return authResponseDto;
  }
}

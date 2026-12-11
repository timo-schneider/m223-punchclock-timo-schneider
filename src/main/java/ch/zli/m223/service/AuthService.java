package ch.zli.m223.service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Set;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.JsonWebToken;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.smallrye.jwt.auth.principal.JWTParser;
import io.smallrye.jwt.auth.principal.ParseException;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import ch.zli.m223.model.ApplicationUser;
import ch.zli.m223.model.ApplicationUser.Role;
import ch.zli.m223.repository.ApplicationUserRepository;

@ApplicationScoped
public class AuthService {

  private static final Duration SIGN_IN_TOLERANCE = Duration.ofSeconds(5);

  @Inject
  ApplicationUserRepository userRepository;

  @Inject
  JWTParser jwtParser;

  @ConfigProperty(name = "mp.jwt.verify.issuer")
  String issuer;

  @ConfigProperty(name = "punchclock.jwt.access-token-lifespan", defaultValue = "900")
  long accessTokenLifespan;

  @ConfigProperty(name = "punchclock.jwt.refresh-token-lifespan", defaultValue = "604800")
  long refreshTokenLifespan;

  @Transactional
  public ApplicationUser register(ApplicationUser user, String rawPassword) {
    if (userRepository.findByEmail(user.getEmail()).isPresent()) {
      throw new ClientErrorException("A user with this email already exists", Response.Status.CONFLICT);
    }

    user.setEmail(normalizeEmail(user.getEmail()));
    user.setPasswordHash(BcryptUtil.bcryptHash(rawPassword));
    user.setRole(Role.StandartUser);
    user.setLastSignInTime(LocalDateTime.now());
    userRepository.persist(user);
    return user;
  }

  @Transactional
  public ApplicationUser authenticate(String email, String rawPassword) {
    ApplicationUser user = userRepository.findByEmail(normalizeEmail(email))
        .filter(u -> BcryptUtil.matches(rawPassword, u.getPasswordHash()))
        .orElseThrow(() -> new ClientErrorException("Invalid email or password", Response.Status.UNAUTHORIZED));

    user.setLastSignInTime(LocalDateTime.now());
    return user;
  }

  public ApplicationUser findById(Long id) {
    return userRepository.findByIdOptional(id)
        .orElseThrow(() -> new NotFoundException("User not found"));
  }

  @Transactional
  public ApplicationUser refresh(String refreshToken) {
    JsonWebToken token = parseRefreshToken(refreshToken);
    ApplicationUser user = userRepository.findByIdOptional(Long.valueOf(token.getSubject()))
        .orElseThrow(this::invalidRefreshToken);

    if (!isIssuedAtLastSignIn(token.getIssuedAtTime(), user.getLastSignInTime())) {
      throw new ClientErrorException("Refresh token already used or invalid", Response.Status.UNAUTHORIZED);
    }

    user.setLastSignInTime(LocalDateTime.now());
    return user;
  }

  private JsonWebToken parseRefreshToken(String refreshToken) {
    try {
      JsonWebToken token = jwtParser.parse(refreshToken);
      if ("refresh".equals(token.getClaim("type"))) {
        return token;
      }
    } catch (ParseException e) {
      throw invalidRefreshToken();
    }
    throw invalidRefreshToken();
  }

  private boolean isIssuedAtLastSignIn(Long issuedAtSeconds, LocalDateTime lastSignInTime) {
    if (issuedAtSeconds == null || lastSignInTime == null) {
      return false;
    }
    Instant issuedAt = Instant.ofEpochSecond(issuedAtSeconds);
    Instant lastSignIn = lastSignInTime.atZone(ZoneId.systemDefault()).toInstant();
    return Duration.between(issuedAt, lastSignIn).abs().compareTo(SIGN_IN_TOLERANCE) <= 0;
  }

  private ClientErrorException invalidRefreshToken() {
    return new ClientErrorException("Invalid refresh token", Response.Status.UNAUTHORIZED);
  }

  public String generateAccessToken(ApplicationUser user) {
    Set<String> groups = user.getRole() == Role.Admin
        ? Set.of(Role.StandartUser.name(), Role.Admin.name())
        : Set.of(user.getRole().name());
    return Jwt.issuer(issuer)
        .upn(user.getEmail())
        .subject(user.getId().toString())
        .groups(groups)
        .claim("type", "access")
        .expiresIn(accessTokenLifespan)
        .sign();
  }

  public String generateRefreshToken(ApplicationUser user) {
    return Jwt.issuer(issuer)
        .subject(user.getId().toString())
        .claim("type", "refresh")
        .expiresIn(refreshTokenLifespan)
        .sign();
  }

  private String normalizeEmail(String email) {
    return email.trim().toLowerCase();
  }
}

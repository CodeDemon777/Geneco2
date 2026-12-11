package com.geneco.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.geneco.exception.BadRequestException;
import com.geneco.exception.UnauthorizedException;
import com.geneco.model.UserAccount;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class AuthService {

  private final DataStoreService store;
  private final ObjectMapper objectMapper = new ObjectMapper();

  @Value("${geneco.auth.jwt-secret:geneco-platform-default-dev-secret-key-2026}")
  private String jwtSecret;

  @Value("${geneco.auth.token-ttl-hours:72}")
  private long tokenTtlHours;

  public AuthService(DataStoreService store) {
    this.store = store;
  }

  public Map<String, Object> register(String name, String email, String password) {
    if (name == null || name.trim().length() < 2) {
      throw new BadRequestException("Full name must be at least 2 characters.");
    }
    if (email == null || !email.contains("@") || email.trim().length() < 5) {
      throw new BadRequestException("Please enter a valid email address.");
    }
    if (password == null || password.length() < 8) {
      throw new BadRequestException("Password must be at least 8 characters long.");
    }

    String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
    boolean exists = store.findAll(UserAccount.class, store.usersMap()).stream()
        .anyMatch(u -> normalizedEmail.equalsIgnoreCase(u.getEmail()));
    if (exists) {
      throw new BadRequestException("An account with this email already exists.");
    }

    UserAccount user = new UserAccount(
        null,
        name.trim(),
        normalizedEmail,
        DataStoreService.hashPassword(password),
        "MEMBER",
        new Date()
    );
    UserAccount saved = store.save(user, UserAccount::getId, UserAccount::setId, store.usersMap());
    return buildAuthResponse(saved);
  }

  public Map<String, Object> login(String email, String password) {
    if (email == null || password == null) {
      throw new UnauthorizedException("Email and password are required.");
    }
    String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
    UserAccount user = store.findAll(UserAccount.class, store.usersMap()).stream()
        .filter(u -> normalizedEmail.equalsIgnoreCase(u.getEmail()))
        .findFirst()
        .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));

    if (!DataStoreService.verifyPassword(password, user.getPasswordHash())) {
      throw new UnauthorizedException("Invalid email or password.");
    }
    return buildAuthResponse(user);
  }

  public Map<String, Object> loginDemo() {
    UserAccount user = store.findAll(UserAccount.class, store.usersMap()).stream()
        .filter(u -> "demo@geneco.org".equalsIgnoreCase(u.getEmail()))
        .findFirst()
        .orElseThrow(() -> new UnauthorizedException("Demo account unavailable."));
    return buildAuthResponse(user);
  }

  public Map<String, Object> verifyToken(String bearerHeader) {
    if (bearerHeader == null || !bearerHeader.startsWith("Bearer ")) {
      throw new UnauthorizedException("Missing or invalid Authorization header.");
    }
    String token = bearerHeader.substring(7).trim();
    String[] parts = token.split("\\.");
    if (parts.length != 3) {
      throw new UnauthorizedException("Malformed authentication token.");
    }

    String expectedSig = sign(parts[0] + "." + parts[1]);
    if (!MessageDigest.isEqual(expectedSig.getBytes(StandardCharsets.UTF_8),
        parts[2].getBytes(StandardCharsets.UTF_8))) {
      throw new UnauthorizedException("Invalid token signature.");
    }

    try {
      String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
      Map<String, Object> claims = objectMapper.readValue(payloadJson, new TypeReference<>() {});
      long exp = Long.parseLong(String.valueOf(claims.getOrDefault("exp", "0")));
      if (Instant.now().getEpochSecond() > exp) {
        throw new UnauthorizedException("Session expired. Please log in again.");
      }
      String userId = String.valueOf(claims.getOrDefault("sub", ""));
      Optional<UserAccount> existing = store.findById(userId, UserAccount.class, store.usersMap());
      if (existing.isPresent()) {
        return sanitizeUser(existing.get());
      }
      Map<String, Object> statelessUser = new LinkedHashMap<>();
      statelessUser.put("id", userId);
      statelessUser.put("name", String.valueOf(claims.getOrDefault("name", "GenEco Member")));
      statelessUser.put("email", String.valueOf(claims.getOrDefault("email", "")));
      statelessUser.put("role", String.valueOf(claims.getOrDefault("role", "MEMBER")));
      return statelessUser;
    } catch (UnauthorizedException e) {
      throw e;
    } catch (Exception e) {
      throw new UnauthorizedException("Invalid authentication token.");
    }
  }

  private Map<String, Object> buildAuthResponse(UserAccount user) {
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("token", generateToken(user));
    result.put("user", sanitizeUser(user));
    return result;
  }

  private Map<String, Object> sanitizeUser(UserAccount user) {
    Map<String, Object> u = new LinkedHashMap<>();
    u.put("id", user.getId());
    u.put("name", user.getName());
    u.put("email", user.getEmail());
    u.put("role", user.getRole());
    return u;
  }

  private String generateToken(UserAccount user) {
    String header = Base64.getUrlEncoder().withoutPadding()
        .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
    long exp = Instant.now().plus(tokenTtlHours, ChronoUnit.HOURS).getEpochSecond();
    Map<String, Object> claims = new LinkedHashMap<>();
    claims.put("sub", user.getId());
    claims.put("name", user.getName());
    claims.put("email", user.getEmail());
    claims.put("role", user.getRole());
    claims.put("exp", exp);
    try {
      String payload = objectMapper.writeValueAsString(claims);
      String encodedPayload = Base64.getUrlEncoder().withoutPadding()
          .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
      String signature = sign(header + "." + encodedPayload);
      return header + "." + encodedPayload + "." + signature;
    } catch (Exception e) {
      throw new IllegalStateException("Unable to serialize token", e);
    }
  }

  private String sign(String data) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
      mac.init(new SecretKeySpec(keyBytes, "HmacSHA256"));
      return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception e) {
      throw new IllegalStateException("Unable to sign token", e);
    }
  }
}

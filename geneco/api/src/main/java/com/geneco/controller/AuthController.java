package com.geneco.controller;

import com.geneco.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/register")
  public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> body) {
    Map<String, Object> res = authService.register(
        body.get("name"),
        body.get("email"),
        body.get("password")
    );
    return ResponseEntity.status(HttpStatus.CREATED).body(res);
  }

  @PostMapping("/login")
  public Map<String, Object> login(@RequestBody Map<String, String> body) {
    return authService.login(body.get("email"), body.get("password"));
  }

  @PostMapping("/demo")
  public Map<String, Object> demoLogin() {
    return authService.loginDemo();
  }

  @GetMapping("/me")
  public Map<String, Object> me(@RequestHeader(value = "Authorization", required = false) String authHeader) {
    return authService.verifyToken(authHeader);
  }
}

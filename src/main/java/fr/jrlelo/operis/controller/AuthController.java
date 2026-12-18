package fr.jrlelo.operis.controller;

import fr.jrlelo.operis.dto.ApiDtos.*;
import fr.jrlelo.operis.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "1. Authentification")
public class AuthController {
  private final AccountService service;

  public AuthController(AccountService service) {
    this.service = service;
  }

  @PostMapping("/signup")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Créer un compte gratuit")
  public AccountResponse signup(@Valid @RequestBody SignupRequest request) {
    return service.signup(request);
  }

  @PostMapping("/login")
  @Operation(summary = "Obtenir un JWT (1 heure)")
  public TokenResponse login(@Valid @RequestBody LoginRequest request) {
    return service.login(request);
  }
}

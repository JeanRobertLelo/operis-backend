package fr.jrlelo.operis.controller;

import fr.jrlelo.operis.dto.ApiDtos.*;
import fr.jrlelo.operis.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")
@SecurityRequirement(name="bearerAuth")
@Tag(name="2. Mon compte")
public class AccountController {
    private final AccountService accounts;
    private final SubscriptionService subscriptions;
    public AccountController(AccountService accounts,SubscriptionService subscriptions){this.accounts=accounts;this.subscriptions=subscriptions;}
    @GetMapping @Operation(summary="Consulter le compte connecté")
    public AccountResponse me(Principal principal){return accounts.me(principal.getName());}
    @GetMapping("/profile") @Operation(summary="Consulter mon profil")
    public ProfileResponse profile(Principal principal){return accounts.profile(principal.getName());}
    @PutMapping("/profile") @Operation(summary="Modifier mon profil (email non modifiable)")
    public ProfileResponse update(Principal principal,@Valid @RequestBody ProfileUpdateRequest request){
        return accounts.updateProfile(principal.getName(),request);
    }
    @GetMapping("/subscription") @Operation(summary="Consulter mon abonnement")
    public SubscriptionResponse subscription(Principal principal){return subscriptions.current(principal.getName());}
    @PutMapping("/subscription") @Operation(summary="Changer d'abonnement (simulation de paiement locale)")
    public SubscriptionResponse change(Principal principal,@Valid @RequestBody PlanRequest request){
        return subscriptions.change(principal.getName(),request.plan());
    }
}

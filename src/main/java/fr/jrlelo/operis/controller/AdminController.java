package fr.jrlelo.operis.controller;

import fr.jrlelo.operis.dto.ApiDtos.AccountResponse;
import fr.jrlelo.operis.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/admin")
@SecurityRequirement(name="bearerAuth") @Tag(name="6. Administration")
public class AdminController {
    private final AccountService accounts;
    public AdminController(AccountService accounts){this.accounts=accounts;}
    @GetMapping("/accounts") @Operation(summary="Lister les comptes (ADMIN plateforme uniquement)")
    public List<AccountResponse> accounts(){return accounts.listAccounts();}
}

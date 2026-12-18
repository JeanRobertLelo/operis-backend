package fr.jrlelo.operis.service;

import fr.jrlelo.operis.dto.ApiDtos.*;
import fr.jrlelo.operis.entity.*;
import fr.jrlelo.operis.exception.ApiException;
import fr.jrlelo.operis.mapper.ApiMapper;
import fr.jrlelo.operis.repository.*;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private final UserAccountRepository accounts;
    private final UserProfileRepository profiles;
    private final SubscriptionRepository plans;
    private final UserSubscriptionRepository subscriptions;
    private final PasswordEncoder passwords;
    private final JwtEncoder encoder;
    private final ApiMapper mapper;
    private final Clock clock;
    private final String issuer;
    private final long ttl;
    private final String dummyHash;

    public AccountService(UserAccountRepository accounts,UserProfileRepository profiles,
                          SubscriptionRepository plans,UserSubscriptionRepository subscriptions,
                          PasswordEncoder passwords,JwtEncoder encoder,ApiMapper mapper,Clock clock,
                          @Value("${operis.security.issuer}") String issuer,
                          @Value("${operis.security.ttl}") long ttl){
        this.accounts=accounts;this.profiles=profiles;this.plans=plans;this.subscriptions=subscriptions;
        this.passwords=passwords;this.encoder=encoder;this.mapper=mapper;this.clock=clock;this.issuer=issuer;this.ttl=ttl;
        this.dummyHash=passwords.encode(UUID.randomUUID().toString());
    }
    public static String normalize(String email){return email.strip().toLowerCase(Locale.ROOT);}
    private static void validatePassword(String password){
        if(password.getBytes(StandardCharsets.UTF_8).length>72)
            throw ApiException.badRequest("PASSWORD_TOO_LONG","Le mot de passe ne doit pas dépasser 72 octets UTF-8 (BCrypt).");
    }
    @Transactional
    public AccountResponse signup(SignupRequest request){
        return mapper.account(createAccount(request.email(),request.password(),Role.USER,Plan.FREE));
    }
    UserAccount createAccount(String email,String password,Role role,Plan plan){
        email=normalize(email);
        validatePassword(password);
        if(accounts.existsByEmail(email))throw ApiException.conflict("EMAIL_ALREADY_EXISTS","Ce compte existe déjà.");
        var now=clock.instant();
        var account=accounts.saveAndFlush(new UserAccount(email,passwords.encode(password),role,now));
        profiles.save(new UserProfile(account));
        subscriptions.save(new UserSubscription(account,plans.findById(plan).orElseThrow(),now));
        return account;
    }
    @Transactional(readOnly=true)
    public TokenResponse login(LoginRequest request){
        validatePassword(request.password());
        Optional<UserAccount> found=accounts.findByEmail(normalize(request.email()));
        boolean valid=passwords.matches(request.password(),found.map(UserAccount::getPassword).orElse(dummyHash));
        if(!valid||found.isEmpty())throw new ApiException(HttpStatus.UNAUTHORIZED,"INVALID_CREDENTIALS","Identifiants invalides.");
        var account=found.orElseThrow();
        var now=clock.instant();
        var claims=JwtClaimsSet.builder().issuer(issuer).subject(account.getEmail())
            .issuedAt(now).expiresAt(now.plusSeconds(ttl)).claim("role",account.getRole().name()).build();
        var header=JwsHeader.with(MacAlgorithm.HS256).build();
        return new TokenResponse(encoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue(),"Bearer",ttl);
    }
    UserAccount requireAccount(String email){
        return accounts.findByEmail(normalize(email)).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"ACCOUNT_NOT_FOUND","Compte introuvable."));
    }
    @Transactional(readOnly=true)
    public AccountResponse me(String email){return mapper.account(requireAccount(email));}
    @Transactional(readOnly=true)
    public ProfileResponse profile(String email){
        return mapper.profile(profiles.findByAccountId(requireAccount(email).getId()).orElseThrow());
    }
    @Transactional
    public ProfileResponse updateProfile(String email,ProfileUpdateRequest request){
        var profile=profiles.findByAccountId(requireAccount(email).getId()).orElseThrow();
        profile.update(request.firstName().strip(),request.lastName().strip(),request.birthDate());
        return mapper.profile(profile);
    }
    @Transactional(readOnly=true)
    public List<AccountResponse> listAccounts(){return accounts.findAll().stream().map(mapper::account).toList();}
}

package fr.jrlelo.operis.service;

import fr.jrlelo.operis.dto.ApiDtos.SubscriptionResponse;
import fr.jrlelo.operis.entity.*;
import fr.jrlelo.operis.exception.ApiException;
import fr.jrlelo.operis.mapper.ApiMapper;
import fr.jrlelo.operis.repository.*;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubscriptionService {
    private final AccountService accounts;
    private final UserSubscriptionRepository subscriptions;
    private final SubscriptionRepository plans;
    private final ApiMapper mapper;
    private final Clock clock;
    private final boolean selfService;
    public SubscriptionService(AccountService accounts,UserSubscriptionRepository subscriptions,
        SubscriptionRepository plans,ApiMapper mapper,Clock clock,@Value("${operis.billing.self-service:false}") boolean selfService){
        this.accounts=accounts;this.subscriptions=subscriptions;this.plans=plans;
        this.mapper=mapper;this.clock=clock;this.selfService=selfService;
    }
    @Transactional(readOnly=true)
    public SubscriptionResponse current(String email){return mapper.subscription(find(accounts.requireAccount(email)));}
    @Transactional
    public SubscriptionResponse change(String email,Plan plan){
        var sub=find(accounts.requireAccount(email));
        if(plan==Plan.PREMIUM&&!selfService)
            throw ApiException.forbidden("PAYMENT_REQUIRED","Activation Premium réservée à un futur flux de paiement vérifié.");
        if(sub.getSubscription().getId()!=plan)sub.change(plans.findById(plan).orElseThrow(),clock.instant());
        return mapper.subscription(sub);
    }
    UserSubscription find(UserAccount account){return subscriptions.findByAccountId(account.getId()).orElseThrow();}
    void requirePremium(UserAccount account){
        if(!find(account).getSubscription().allowsCsv())
            throw ApiException.forbidden("PREMIUM_REQUIRED","L'export CSV nécessite un abonnement Premium.");
    }
}

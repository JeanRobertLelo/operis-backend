package fr.jrlelo.operis.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "user_subscriptions")
public class UserSubscription {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "account_id", nullable = false, unique = true)
  private UserAccount account;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "subscription_id", nullable = false)
  private Subscription subscription;

  @Column(nullable = false)
  private Instant updatedAt;

  protected UserSubscription() {}

  public UserSubscription(UserAccount account, Subscription subscription, Instant now) {
    this.account = account;
    change(subscription, now);
  }

  public void change(Subscription subscription, Instant now) {
    this.subscription = subscription;
    this.updatedAt = now;
  }

  public Subscription getSubscription() {
    return subscription;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}

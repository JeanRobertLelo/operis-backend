package fr.jrlelo.operis.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "user_profiles")
public class UserProfile {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "account_id", unique = true, nullable = false)
  private UserAccount account;

  @Column(length = 100)
  private String firstName;

  @Column(length = 100)
  private String lastName;

  private LocalDate birthDate;

  protected UserProfile() {}

  public UserProfile(UserAccount account) {
    this.account = account;
  }

  public void update(String firstName, String lastName, LocalDate birthDate) {
    this.firstName = firstName;
    this.lastName = lastName;
    this.birthDate = birthDate;
  }

  public Long getId() {
    return id;
  }

  public String getEmail() {
    return account.getEmail();
  }

  public String getFirstName() {
    return firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public LocalDate getBirthDate() {
    return birthDate;
  }
}

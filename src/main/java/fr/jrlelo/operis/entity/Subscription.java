package fr.jrlelo.operis.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "subscriptions")
public class Subscription {
  @Id
  @Enumerated(EnumType.STRING)
  @Column(length = 20)
  private Plan id;

  @Column(nullable = false, length = 100)
  private String name;

  @Column(nullable = false, length = 500)
  private String description;

  protected Subscription() {}

  public Plan getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public boolean allowsCsv() {
    return id == Plan.PREMIUM;
  }
}

package fr.jrlelo.operis.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "task_status_history")
public class TaskStatusHistory {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "task_id", nullable = false)
  private Task task;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private TaskStatus status;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "actor_id", nullable = false)
  private UserAccount actor;

  @Column(nullable = false)
  private Instant createdAt;

  protected TaskStatusHistory() {}

  public TaskStatusHistory(Task task, TaskStatus status, UserAccount actor, Instant now) {
    this.task = task;
    this.status = status;
    this.actor = actor;
    this.createdAt = now;
  }

  public Long getId() {
    return id;
  }

  public TaskStatus getStatus() {
    return status;
  }

  public UserAccount getActor() {
    return actor;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}

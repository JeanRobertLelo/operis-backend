package fr.jrlelo.operis.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "tasks")
public class Task {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 200)
  private String title;

  @Column(nullable = false, length = 4000)
  private String description;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "owner_id", nullable = false, updatable = false)
  private UserAccount owner;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "assigned_to_id")
  private UserAccount assignedTo;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private TaskStatus status;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "project_id", nullable = false, updatable = false)
  private Project project;

  @Column(nullable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private Instant updatedAt;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "last_actor_id", nullable = false)
  private UserAccount lastActor;

  @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("createdAt ASC, id ASC")
  private final List<TaskStatusHistory> historyTasks = new ArrayList<>();

  protected Task() {}

  public Task(
      Project project,
      UserAccount owner,
      String title,
      String description,
      UserAccount assignedTo,
      Instant now) {
    this.project = project;
    this.owner = owner;
    this.title = title;
    this.description = description;
    this.assignedTo = assignedTo;
    this.createdAt = now;
    this.status = TaskStatus.TODO;
    historyTasks.add(new TaskStatusHistory(this, status, owner, now));
    touch(owner, now);
  }

  private void touch(UserAccount actor, Instant now) {
    updatedAt = now;
    lastActor = actor;
  }

  public void update(String title, String description, UserAccount actor, Instant now) {
    boolean changed = false;
    if (title != null && !title.equals(this.title)) {
      this.title = title;
      changed = true;
    }
    if (description != null && !description.equals(this.description)) {
      this.description = description;
      changed = true;
    }
    if (changed) touch(actor, now);
  }

  public void assign(UserAccount account, UserAccount actor, Instant now) {
    if (!Objects.equals(
        assignedTo == null ? null : assignedTo.getId(), account == null ? null : account.getId())) {
      assignedTo = account;
      touch(actor, now);
    }
  }

  public void changeStatus(TaskStatus next, UserAccount actor, Instant now) {
    if (status != next) {
      status = next;
      historyTasks.add(new TaskStatusHistory(this, next, actor, now));
      touch(actor, now);
    }
  }

  public Long getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getDescription() {
    return description;
  }

  public UserAccount getOwner() {
    return owner;
  }

  public UserAccount getAssignedTo() {
    return assignedTo;
  }

  public TaskStatus getStatus() {
    return status;
  }

  public Project getProject() {
    return project;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public UserAccount getLastActor() {
    return lastActor;
  }

  public List<TaskStatusHistory> getHistoryTasks() {
    return historyTasks;
  }
}

package fr.jrlelo.operis.service;

import fr.jrlelo.operis.entity.*;
import fr.jrlelo.operis.exception.ApiException;
import fr.jrlelo.operis.repository.*;
import org.springframework.stereotype.Component;

@Component
public class ProjectAccess {
  private final ProjectRepository projects;
  private final UserAccountRepository accounts;

  public ProjectAccess(ProjectRepository projects, UserAccountRepository accounts) {
    this.projects = projects;
    this.accounts = accounts;
  }

  public Project read(Long id, UserAccount actor) {
    return checked(projects.findById(id).orElseThrow(() -> missing(id)), actor);
  }

  public Project write(Long id, UserAccount actor) {
    // Toutes les mutations (tâches, membres, archivage) prennent le même verrou.
    var project = checked(projects.lockById(id).orElseThrow(() -> missing(id)), actor);
    if (project.isArchived())
      throw ApiException.conflict("PROJECT_ARCHIVED", "Ce projet est archivé et en lecture seule.");
    return project;
  }

  private Project checked(Project project, UserAccount actor) {
    if (!project.hasMember(actor.getId()))
      throw ApiException.forbidden("NOT_PROJECT_MEMBER", "Vous n'êtes pas membre de ce projet.");
    return project;
  }

  private ApiException missing(Long id) {
    return ApiException.notFound("PROJECT_NOT_FOUND", "Projet " + id + " introuvable.");
  }

  public UserAccount assignee(Project p, Long id) {
    if (id == null) return null;
    if (!p.hasMember(id))
      throw ApiException.badRequest(
          "ASSIGNEE_NOT_MEMBER", "Le destinataire doit être membre du projet.");
    return accounts
        .findById(id)
        .orElseThrow(() -> ApiException.notFound("ACCOUNT_NOT_FOUND", "Compte introuvable."));
  }
}

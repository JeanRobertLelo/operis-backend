package fr.jrlelo.operis.service;

import fr.jrlelo.operis.entity.*;
import fr.jrlelo.operis.repository.*;
import java.time.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name="operis.demo.enabled",havingValue="true")
public class DemoData implements ApplicationRunner {
    private final AccountService service;
    private final UserAccountRepository accounts;
    private final UserProfileRepository profiles;
    private final ProjectRepository projects;
    private final TaskRepository tasks;
    public DemoData(AccountService service,UserAccountRepository accounts,UserProfileRepository profiles,
                    ProjectRepository projects,TaskRepository tasks){
        this.service=service;this.accounts=accounts;this.profiles=profiles;this.projects=projects;this.tasks=tasks;
    }
    @Override @Transactional
    public void run(ApplicationArguments args){
        // Idempotence: installation des données une seule fois.
        if(accounts.existsByEmail("admin@operis.test"))return;
        var admin=service.createAccount("admin@operis.test","AdminDemo2026!",Role.ADMIN,Plan.PREMIUM);
        var user=service.createAccount("user@operis.test","UserDemo2026!",Role.USER,Plan.FREE);
        var peter=service.createAccount("peter@operis.test","PeterDemo2026!",Role.USER,Plan.FREE);
        profiles.findByAccountId(admin.getId()).orElseThrow().update("Alice","Martin",LocalDate.of(1990,4,12));
        profiles.findByAccountId(user.getId()).orElseThrow().update("Thomas","Moreau",LocalDate.of(1995,8,21));
        profiles.findByAccountId(peter.getId()).orElseThrow().update("Peter","Durand",LocalDate.of(1992,2,20));
        var project=new Project(admin,"Refonte portail client","Modernisation du parcours client et des API.");
        project.addMember(user); projects.saveAndFlush(project);
        var t1=new Task(project,admin,"Analyser les besoins","Atelier avec les équipes métiers.",user,Instant.parse("2024-01-03T09:00:00Z"));
        t1.changeStatus(TaskStatus.IN_PROGRESS,user,Instant.parse("2024-01-08T10:00:00Z"));
        t1.changeStatus(TaskStatus.DONE,user,Instant.parse("2024-01-20T14:00:00Z"));
        tasks.save(t1);
        var t2=new Task(project,user,"Développer les API","Endpoints REST et validations.",user,Instant.parse("2024-01-10T09:00:00Z"));
        t2.changeStatus(TaskStatus.IN_PROGRESS,user,Instant.parse("2024-01-25T10:00:00Z"));
        tasks.save(t2);
        tasks.save(new Task(project,admin,"Préparer les tests","Plan de tests fonctionnels.",null,Instant.parse("2024-01-28T13:00:00Z")));
        projects.save(new Project(peter,"Migration comptable","Projet privé d'un autre utilisateur."));
    }
}

package fr.jrlelo.operis.service;

import fr.jrlelo.operis.dto.ApiDtos.*;
import fr.jrlelo.operis.entity.*;
import fr.jrlelo.operis.exception.ApiException;
import fr.jrlelo.operis.mapper.ApiMapper;
import fr.jrlelo.operis.repository.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {
    private final AccountService accounts;
    private final UserAccountRepository accountRepository;
    private final ProjectRepository projects;
    private final TaskRepository tasks;
    private final ProjectAccess access;
    private final ApiMapper mapper;
    public ProjectService(AccountService accounts,UserAccountRepository accountRepository,ProjectRepository projects,
                          TaskRepository tasks,ProjectAccess access,ApiMapper mapper){
        this.accounts=accounts;this.accountRepository=accountRepository;this.projects=projects;
        this.tasks=tasks;this.access=access;this.mapper=mapper;
    }
    @Transactional
    public ProjectResponse create(String email,ProjectCreateRequest request){
        var actor=accounts.requireAccount(email);
        var project=projects.save(new Project(actor,request.name().strip(),request.description()==null?"":request.description()));
        return mapper.project(project,List.of());
    }
    @Transactional(readOnly=true)
    public List<ProjectSummary> list(String email,boolean archived){
        return projects.findVisible(accounts.requireAccount(email).getId(),archived).stream().map(mapper::summary).toList();
    }
    @Transactional(readOnly=true)
    public ProjectResponse get(String email,Long id){return response(access.read(id,accounts.requireAccount(email)));}
    @Transactional
    public ProjectResponse update(String email,Long id,ProjectPatchRequest request){
        var project=access.write(id,accounts.requireAccount(email));
        if(request.name()!=null&&request.name().isBlank())throw ApiException.badRequest("INVALID_NAME","Le nom est obligatoire.");
        project.update(request.name()==null?null:request.name().strip(),request.description());
        return response(project);
    }
    @Transactional
    public void archive(String email,Long id){
        var actor=accounts.requireAccount(email);
        var project=access.write(id,actor);
        if(!project.isOwner(actor.getId()))throw ApiException.forbidden("OWNER_REQUIRED","Seul le propriétaire peut archiver le projet.");
        if(tasks.existsByProjectIdAndStatusNot(id,TaskStatus.DONE))
            throw ApiException.conflict("UNFINISHED_TASKS","Toutes les tâches doivent être terminées pour archiver le projet.");
        project.archive();
    }
    @Transactional
    public ProjectResponse addMember(String email,Long id,MemberRequest request){
        var project=access.write(id,accounts.requireAccount(email));
        var member=accountRepository.findByEmail(AccountService.normalize(request.email()))
                .orElseThrow(()->ApiException.notFound("ACCOUNT_NOT_FOUND","L'utilisateur doit d'abord créer un compte."));
        if(project.hasMember(member.getId()))throw ApiException.conflict("ALREADY_MEMBER","L'utilisateur est déjà membre.");
        project.addMember(member);
        return response(project);
    }
    @Transactional
    public void removeMember(String email,Long id,Long memberId){
        var project=access.write(id,accounts.requireAccount(email));
        if(project.isOwner(memberId))throw ApiException.conflict("OWNER_IMMUTABLE","Impossible de retirer le propriétaire.");
        if(!project.hasMember(memberId))throw ApiException.notFound("MEMBER_NOT_FOUND","Membre introuvable.");
        if(tasks.existsByProjectIdAndAssignedToId(id,memberId))
            throw ApiException.conflict("MEMBER_HAS_TASKS","Désassignez ou réattribuez ses tâches avant de retirer ce membre.");
        project.removeMember(memberId);
    }
    private ProjectResponse response(Project p){return mapper.project(p,tasks.findByProjectIdOrderById(p.getId()));}
}

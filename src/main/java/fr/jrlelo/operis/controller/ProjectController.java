package fr.jrlelo.operis.controller;

import fr.jrlelo.operis.dto.ApiDtos.*;
import fr.jrlelo.operis.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/projects")
@SecurityRequirement(name="bearerAuth") @Tag(name="3. Projets et membres")
public class ProjectController {
    private final ProjectService service;
    public ProjectController(ProjectService service){this.service=service;}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary="Créer un projet; propriétaire = utilisateur connecté")
    public ProjectResponse create(Principal p,@Valid @RequestBody ProjectCreateRequest request){return service.create(p.getName(),request);}
    @GetMapping @Operation(summary="Lister mes projets actifs ou archivés")
    public List<ProjectSummary> list(Principal p,@RequestParam(defaultValue="false") boolean archived){return service.list(p.getName(),archived);}
    @GetMapping("/{projectId}") @Operation(summary="Consulter un projet avec membres, tâches et avancement")
    public ProjectResponse get(Principal p,@PathVariable Long projectId){return service.get(p.getName(),projectId);}
    @PatchMapping("/{projectId}") @Operation(summary="Modifier le nom ou la description")
    public ProjectResponse update(Principal p,@PathVariable Long projectId,@Valid @RequestBody ProjectPatchRequest request){
        return service.update(p.getName(),projectId,request);
    }
    @DeleteMapping("/{projectId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary="Archiver un projet (propriétaire et toutes tâches terminées)")
    public void archive(Principal p,@PathVariable Long projectId){service.archive(p.getName(),projectId);}
    @PostMapping("/{projectId}/members") @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary="Ajouter un utilisateur existant en tant qu'ADMIN du projet")
    public ProjectResponse addMember(Principal p,@PathVariable Long projectId,@Valid @RequestBody MemberRequest request){
        return service.addMember(p.getName(),projectId,request);
    }
    @DeleteMapping("/{projectId}/members/{memberId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary="Retirer un membre (sauf propriétaire; sans tâche assignée)")
    public void removeMember(Principal p,@PathVariable Long projectId,@PathVariable Long memberId){
        service.removeMember(p.getName(),projectId,memberId);
    }
}

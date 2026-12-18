package fr.jrlelo.operis.controller;

import fr.jrlelo.operis.dto.ApiDtos.*;
import fr.jrlelo.operis.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/projects/{projectId}/tasks")
@SecurityRequirement(name="bearerAuth") @Tag(name="4. Tâches")
public class TaskController {
    private final TaskService service;
    public TaskController(TaskService service){this.service=service;}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary="Créer une tâche TODO; historique automatique")
    public TaskResponse create(Principal p,@PathVariable Long projectId,@Valid @RequestBody TaskCreateRequest request){
        return service.create(p.getName(),projectId,request);
    }
    @GetMapping @Operation(summary="Lister les tâches du projet")
    public List<TaskResponse> list(Principal p,@PathVariable Long projectId){return service.list(p.getName(),projectId);}
    @GetMapping("/{taskId}") @Operation(summary="Consulter une tâche")
    public TaskResponse get(Principal p,@PathVariable Long projectId,@PathVariable Long taskId){
        return service.get(p.getName(),projectId,taskId);
    }
    @PatchMapping("/{taskId}") @Operation(summary="Modifier le titre ou la description")
    public TaskResponse update(Principal p,@PathVariable Long projectId,@PathVariable Long taskId,@Valid @RequestBody TaskPatchRequest request){
        return service.update(p.getName(),projectId,taskId,request);
    }
    @PutMapping("/{taskId}/assignment") @Operation(summary="Assigner à un membre ou désassigner (assignedTo: null)")
    public TaskResponse assign(Principal p,@PathVariable Long projectId,@PathVariable Long taskId,@Valid @RequestBody TaskAssignmentRequest request){
        return service.assign(p.getName(),projectId,taskId,request);
    }
    @PutMapping("/{taskId}/status") @Operation(summary="Faire évoluer le statut; historique automatique")
    public TaskResponse status(Principal p,@PathVariable Long projectId,@PathVariable Long taskId,@Valid @RequestBody TaskStatusRequest request){
        return service.status(p.getName(),projectId,taskId,request);
    }
    @GetMapping("/{taskId}/history") @Operation(summary="Consulter la chronologie des statuts")
    public List<HistoryResponse> history(Principal p,@PathVariable Long projectId,@PathVariable Long taskId){
        return service.history(p.getName(),projectId,taskId);
    }
    @DeleteMapping("/{taskId}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary="Supprimer une tâche et son historique")
    public void delete(Principal p,@PathVariable Long projectId,@PathVariable Long taskId){
        service.delete(p.getName(),projectId,taskId);
    }
}

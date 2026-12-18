package fr.jrlelo.operis.service;

import fr.jrlelo.operis.dto.ApiDtos.*;
import fr.jrlelo.operis.entity.*;
import fr.jrlelo.operis.exception.ApiException;
import fr.jrlelo.operis.mapper.ApiMapper;
import fr.jrlelo.operis.repository.TaskRepository;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {
    private final AccountService accounts;
    private final ProjectAccess access;
    private final TaskRepository tasks;
    private final ApiMapper mapper;
    private final Clock clock;
    public TaskService(AccountService accounts,ProjectAccess access,TaskRepository tasks,ApiMapper mapper,Clock clock){
        this.accounts=accounts;this.access=access;this.tasks=tasks;this.mapper=mapper;this.clock=clock;
    }
    @Transactional
    public TaskResponse create(String email,Long projectId,TaskCreateRequest request){
        var actor=accounts.requireAccount(email);
        var project=access.write(projectId,actor);
        var task=new Task(project,actor,request.title().strip(),request.description()==null?"":request.description(),
                          access.assignee(project,request.assignedTo()),clock.instant());
        return mapper.task(tasks.saveAndFlush(task));
    }
    @Transactional(readOnly=true)
    public List<TaskResponse> list(String email,Long projectId){
        access.read(projectId,accounts.requireAccount(email));
        return tasks.findByProjectIdOrderById(projectId).stream().map(mapper::task).toList();
    }
    @Transactional(readOnly=true)
    public TaskResponse get(String email,Long projectId,Long taskId){
        access.read(projectId,accounts.requireAccount(email));return mapper.task(find(projectId,taskId));
    }
    @Transactional(readOnly=true)
    public List<HistoryResponse> history(String email,Long projectId,Long taskId){
        access.read(projectId,accounts.requireAccount(email));
        return find(projectId,taskId).getHistoryTasks().stream().map(mapper::history).toList();
    }
    @Transactional
    public TaskResponse update(String email,Long projectId,Long taskId,TaskPatchRequest request){
        var actor=accounts.requireAccount(email);access.write(projectId,actor);
        if(request.title()!=null&&request.title().isBlank())throw ApiException.badRequest("INVALID_TITLE","Le titre est obligatoire.");
        var task=find(projectId,taskId);
        task.update(request.title()==null?null:request.title().strip(),request.description(),actor,clock.instant());
        return mapper.task(task);
    }
    @Transactional
    public TaskResponse assign(String email,Long projectId,Long taskId,TaskAssignmentRequest request){
        var actor=accounts.requireAccount(email);
        var project=access.write(projectId,actor);
        var task=find(projectId,taskId);task.assign(access.assignee(project,request.assignedTo()),actor,clock.instant());
        return mapper.task(task);
    }
    @Transactional
    public TaskResponse status(String email,Long projectId,Long taskId,TaskStatusRequest request){
        var actor=accounts.requireAccount(email);access.write(projectId,actor);
        var task=find(projectId,taskId);task.changeStatus(request.status(),actor,clock.instant());
        tasks.flush();return mapper.task(task);
    }
    @Transactional
    public void delete(String email,Long projectId,Long taskId){
        access.write(projectId,accounts.requireAccount(email));tasks.delete(find(projectId,taskId));
    }
    private Task find(Long projectId,Long taskId){
        return tasks.findByIdAndProjectId(taskId,projectId)
                .orElseThrow(()->ApiException.notFound("TASK_NOT_FOUND","Tâche introuvable dans ce projet."));
    }
}

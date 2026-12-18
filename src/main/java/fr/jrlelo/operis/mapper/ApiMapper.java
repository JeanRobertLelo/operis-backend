package fr.jrlelo.operis.mapper;

import fr.jrlelo.operis.dto.ApiDtos.*;
import fr.jrlelo.operis.entity.*;
import org.springframework.stereotype.Component;
import java.util.Comparator;
import java.util.List;

@Component
public class ApiMapper {
    public AccountResponse account(UserAccount a){return new AccountResponse(a.getId(),a.getEmail(),a.getRole(),a.getCreatedAt(),a.getUpdatedAt());}
    public ProfileResponse profile(UserProfile p){return new ProfileResponse(p.getId(),p.getEmail(),p.getFirstName(),p.getLastName(),p.getBirthDate());}
    public MemberResponse member(UserAccount a){return a==null?null:new MemberResponse(a.getId(),a.getEmail(),"ADMIN");}
    public HistoryResponse history(TaskStatusHistory h){return new HistoryResponse(h.getId(),h.getStatus(),h.getCreatedAt(),h.getActor().getEmail());}
    public TaskResponse task(Task t){
        return new TaskResponse(t.getId(),t.getTitle(),t.getDescription(),t.getOwner().getEmail(),member(t.getAssignedTo()),
            t.getStatus(),t.getProject().getId(),t.getCreatedAt(),t.getUpdatedAt(),t.getLastActor().getEmail(),
            t.getHistoryTasks().stream().map(this::history).toList());
    }
    public ProjectSummary summary(Project p){return new ProjectSummary(p.getId(),p.getName(),p.getDescription(),p.getOwner().getEmail(),p.isArchived());}
    public ProjectResponse project(Project p,List<Task> tasks){
        return new ProjectResponse(p.getId(),p.getName(),p.getDescription(),p.getOwner().getEmail(),p.isArchived(),
            p.getMembers().stream().sorted(Comparator.comparing(UserAccount::getId)).map(this::member).toList(),
            tasks.stream().map(this::task).toList(),tasks.size(),tasks.stream().filter(t->t.getStatus()==TaskStatus.DONE).count());
    }
    public SubscriptionResponse subscription(UserSubscription s){
        var plan=s.getSubscription();
        return new SubscriptionResponse(plan.getId(),plan.getName(),plan.getDescription(),plan.allowsCsv(),s.getUpdatedAt());
    }
}

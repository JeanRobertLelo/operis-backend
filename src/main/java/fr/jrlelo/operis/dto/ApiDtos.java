package fr.jrlelo.operis.dto;

import fr.jrlelo.operis.entity.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.List;

public final class ApiDtos {
    private ApiDtos(){}
    public record SignupRequest(@NotBlank @Email @Size(max=254) String email,
                                @NotBlank @Size(min=6,max=72) String password){}
    public record LoginRequest(@NotBlank @Email @Size(max=254) String email,
                               @NotBlank @Size(max=72) String password){}
    public record TokenResponse(String accessToken,String tokenType,long expiresIn){}
    public record AccountResponse(Long id,String email,Role role,Instant createdAt,Instant updatedAt){}
    public record ProfileUpdateRequest(@NotBlank @Size(max=100) String firstName,
                                       @NotBlank @Size(max=100) String lastName,
                                       @PastOrPresent LocalDate birthDate){}
    public record ProfileResponse(Long id,String email,String firstName,String lastName,LocalDate birthDate){}
    public record MemberResponse(Long id,String email,String role){}
    public record ProjectCreateRequest(@NotBlank @Size(max=150) String name,
                                       @Size(max=4000) String description){}
    public record ProjectPatchRequest(@Size(max=150) String name,@Size(max=4000) String description){}
    public record MemberRequest(@NotBlank @Email @Size(max=254) String email){}
    public record ProjectSummary(Long id,String name,String description,String owner,boolean archived){}
    public record ProjectResponse(Long id,String name,String description,String owner,boolean archived,
                                  List<MemberResponse> members,List<TaskResponse> tasks,long totalTasks,long completedTasks){}
    public record TaskCreateRequest(@NotBlank @Size(max=200) String title,
                                   @Size(max=4000) String description,
                                   @Positive Long assignedTo){}
    public record TaskPatchRequest(@Size(max=200) String title,@Size(max=4000) String description){}
    public record TaskAssignmentRequest(@Positive Long assignedTo){}
    public record TaskStatusRequest(@NotNull TaskStatus status){}
    public record HistoryResponse(Long id,TaskStatus status,Instant createdAt,String actor){}
    public record TaskResponse(Long id,String title,String description,String owner,MemberResponse assignedTo,
                               TaskStatus status,Long projectId,Instant createdAt,Instant updatedAt,
                               String lastActor,List<HistoryResponse> historyTasks){}
    public record PlanRequest(@NotNull Plan plan){}
    public record SubscriptionResponse(Plan plan,String name,String description,boolean csvExport,Instant updatedAt){}
}

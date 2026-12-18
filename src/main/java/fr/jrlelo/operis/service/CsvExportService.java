package fr.jrlelo.operis.service;

import fr.jrlelo.operis.entity.*;
import fr.jrlelo.operis.exception.ApiException;
import fr.jrlelo.operis.repository.TaskRepository;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CsvExportService {
    private final AccountService accounts;
    private final ProjectAccess access;
    private final SubscriptionService subscription;
    private final TaskRepository tasks;
    public CsvExportService(AccountService accounts,ProjectAccess access,SubscriptionService subscription,TaskRepository tasks){
        this.accounts=accounts;this.access=access;this.subscription=subscription;this.tasks=tasks;
    }

    static String escape(String text){
        // Protection des tableurs contre l'injection de formules; guillemets RFC 4180.
        String value=text==null?"":text;
        String stripped=value.stripLeading();
        if((!stripped.isEmpty()&&"=+-@".indexOf(stripped.charAt(0))>=0)
           ||value.startsWith("\t")||value.startsWith("\r")||value.startsWith("\n"))value="'"+value;
        return "\""+value.replace("\"","\"\"")+"\"";
    }

    @Transactional(readOnly=true)
    public byte[] export(String email,Long projectId,TaskStatus status,LocalDate start,LocalDate end){
        if(status==null||start==null||end==null||end.isBefore(start)||end.equals(LocalDate.MAX))
            throw ApiException.badRequest("INVALID_PERIOD","Le statut, les dates et une période valide sont obligatoires.");
        var actor=accounts.requireAccount(email);access.read(projectId,actor);subscription.requirePremium(actor);
        var startInstant=start.atStartOfDay(ZoneOffset.UTC).toInstant();
        var endExclusive=end.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        var csv=new StringBuilder("\uFEFF").append("nom,description,date_creation,proprietaire,date_derniere_action,auteur_derniere_action,statut_actuel\r\n");
        for(Task task:tasks.findForExport(projectId,status,startInstant,endExclusive)){
            csv.append(Stream.of(task.getTitle(),task.getDescription(),task.getCreatedAt().toString(),
                task.getOwner().getEmail(),task.getUpdatedAt().toString(),task.getLastActor().getEmail(),task.getStatus().name())
                .map(CsvExportService::escape).collect(Collectors.joining(","))).append("\r\n");
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }
}

package fr.jrlelo.operis.controller;

import fr.jrlelo.operis.entity.TaskStatus;
import fr.jrlelo.operis.service.CsvExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.security.Principal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/projects/{projectId}/export")
@SecurityRequirement(name="bearerAuth") @Tag(name="5. Export Premium")
public class ExportController {
    private final CsvExportService service;
    public ExportController(CsvExportService service){this.service=service;}
    @GetMapping(value="/csv",produces="text/csv")
    @Operation(summary="Exporter les tâches ayant atteint le statut pendant la période (UTC, dates inclusives)")
    public ResponseEntity<byte[]> export(Principal p,@PathVariable Long projectId,@RequestParam TaskStatus status,
                @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
                @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate){
        byte[] content=service.export(p.getName(),projectId,status,startDate,endDate);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
            .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"operis-project-"+projectId+".csv\"")
            .body(content);
    }
}

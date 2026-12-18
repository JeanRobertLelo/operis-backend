package fr.jrlelo.operis;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT, properties="operis.test-schema=http_tests")
@ActiveProfiles("test")
class OperisApiIntegrationTest {
    @LocalServerPort int port;
    private final HttpClient http=HttpClient.newHttpClient();
    private record Result(int status,String body,HttpHeaders headers){
        Result expect(int expected){assertEquals(expected,status,body);return this;}
        <T> T get(String path){return JsonPath.read(body,path);}
        long id(){return ((Number)get("$.id")).longValue();}
        Result code(String code){assertEquals(code,(String)get("$.code"));return this;}
    }
    private Result call(String method,String path,String token,String body) throws Exception {
        var request=HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+path)).timeout(Duration.ofSeconds(30));
        if(token!=null)request.header("Authorization","Bearer "+token);
        if(body!=null)request.header("Content-Type","application/json");
        var response=http.send(request.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
        return new Result(response.statusCode(),response.body(),response.headers());
    }
    private Result signup(String email) throws Exception {
        return call("POST","/api/auth/signup",null,"{\"email\":\""+email+"\",\"password\":\"Test123!\"}").expect(201);
    }
    private String login(String email) throws Exception {
        return call("POST","/api/auth/login",null,"{\"email\":\""+email+"\",\"password\":\"Test123!\"}").expect(200).get("$.accessToken");
    }
    @Test void signupValidationAndProfile() throws Exception {
        String email="case-"+UUID.randomUUID()+"@example.test";
        call("POST","/api/auth/signup",null,"{\"email\":\"incorrect\",\"password\":\"abc\"}").expect(400).code("VALIDATION_ERROR");
        signup(email);
        call("POST","/api/auth/signup",null,"{\"email\":\""+email.toUpperCase()+"\",\"password\":\"Test123!\"}").expect(409).code("EMAIL_ALREADY_EXISTS");
        call("POST","/api/auth/login",null,"{\"email\":\""+email+"\",\"password\":\"badpass\"}").expect(401);
        call("GET","/api/me",null,null).expect(401);
        call("GET","/api/me","invalid-token",null).expect(401);
        var jwt=login(email);
        assertEquals("USER",(String)call("GET","/api/me",jwt,null).expect(200).get("$.role"));
        call("GET","/api/admin/accounts",jwt,null).expect(403);
        call("PUT","/api/me/profile",jwt,"{\"firstName\":\"\",\"lastName\":\"Martin\"}").expect(400);
        assertEquals(email,(String)call("PUT","/api/me/profile",jwt,"{\"firstName\":\"Alice\",\"lastName\":\"Martin\",\"birthDate\":\"1990-04-12\"}").expect(200).get("$.email"));
        assertEquals("Alice",(String)call("GET","/api/me/profile",jwt,null).expect(200).get("$.firstName"));
        call("PUT","/api/me/profile",jwt,"{\"firstName\":\"Alice\",\"lastName\":\"Martin\",\"email\":\"new@example.test\"}").expect(400);
    }
    @Test void collaborativeProjectAndPremiumLifecycle() throws Exception {
        String suffix=UUID.randomUUID()+"@example.test";
        String owner="owner-"+suffix, member="member-"+suffix, stranger="stranger-"+suffix;
        signup(owner);long memberId=signup(member).id();long strangerId=signup(stranger).id();
        String o=login(owner),m=login(member),s=login(stranger);
        var project=call("POST","/api/projects",o,"{\"name\":\"OPERIS test\",\"description\":\"Projet collaboratif\"}").expect(201);
        String p="/api/projects/"+project.id();
        assertEquals(owner,(String)project.get("$.owner"));
        assertEquals(1,((Number)project.get("$.members.length()")).intValue());
        call("GET",p,s,null).expect(403).code("NOT_PROJECT_MEMBER");
        call("GET","/api/projects/999999999",o,null).expect(404);
        call("POST",p+"/members",o,"{\"email\":\"absent@example.test\"}").expect(404);
        call("POST",p+"/members",o,"{\"email\":\""+member+"\"}").expect(201);
        call("POST",p+"/members",o,"{\"email\":\""+member+"\"}").expect(409);
        call("PATCH",p,m,"{\"name\":\"OPERIS v2\"}").expect(200);
        call("PATCH",p,m,"{\"owner\":\""+member+"\"}").expect(400);
        call("POST",p+"/tasks",m,"{\"title\":\"Invalid assignment\",\"assignedTo\":"+strangerId+"}").expect(400);
        var task=call("POST",p+"/tasks",m,"{\"title\":\"Analyse, phase 1\",\"description\":\"=2+2\",\"assignedTo\":"+memberId+"}").expect(201);
        String t=p+"/tasks/"+task.id();
        assertEquals(member,(String)task.get("$.owner"));assertEquals("TODO",(String)task.get("$.status"));
        assertEquals(1,((Number)task.get("$.historyTasks.length()")).intValue());
        call("DELETE",p,m,null).expect(403).code("OWNER_REQUIRED");
        call("DELETE",p,o,null).expect(409).code("UNFINISHED_TASKS");
        call("DELETE",p+"/members/"+memberId,o,null).expect(409).code("MEMBER_HAS_TASKS");
        call("PUT",t+"/status",m,"{\"status\":\"IN_PROGRESS\"}").expect(200);
        call("PUT",t+"/status",o,"{\"status\":\"DONE\"}").expect(200);
        var repeated=call("PUT",t+"/status",o,"{\"status\":\"DONE\"}").expect(200);
        assertEquals(3,((Number)repeated.get("$.historyTasks.length()")).intValue());
        assertEquals(3,((Number)call("GET",t+"/history",m,null).expect(200).get("$.length()")).intValue());
        assertEquals(1,((Number)call("GET",p,o,null).expect(200).get("$.completedTasks")).intValue());
        var date=LocalDate.now(ZoneOffset.UTC);
        String export=p+"/export/csv?status=DONE&startDate="+date+"&endDate="+date;
        call("GET",export,o,null).expect(403).code("PREMIUM_REQUIRED");
        call("PUT","/api/me/subscription",o,"{\"plan\":\"PREMIUM\"}").expect(200);
        var csv=call("GET",export,o,null).expect(200);
        assertTrue(csv.body.contains("Analyse, phase 1"));assertTrue(csv.body.contains("'=2+2"));
        assertTrue(csv.body.contains(owner));assertTrue(csv.body.contains(member));
        assertTrue(csv.headers.firstValue("Content-Disposition").orElse("").contains(".csv"));
        call("GET",p+"/export/csv?status=DONE",o,null).expect(400);
        call("GET",p+"/export/csv?status=DONE&startDate=2024-02-01&endDate=2024-01-01",o,null).expect(400);
        // Une tâche passée à IN_PROGRESS puis DONE doit rester dans l'export historique IN_PROGRESS.
        var historical=call("GET",p+"/export/csv?status=IN_PROGRESS&startDate="+date+"&endDate="+date,o,null).expect(200);
        assertTrue(historical.body.contains("Analyse, phase 1"));assertTrue(historical.body.contains("DONE"));
        var outside=call("GET",p+"/export/csv?status=DONE&startDate=2000-01-01&endDate=2000-01-31",o,null).expect(200);
        assertFalse(outside.body.contains("Analyse, phase 1"));
        var other=call("POST","/api/projects",o,"{\"name\":\"Autre projet\"}").expect(201);
        call("GET","/api/projects/"+other.id()+"/tasks/"+task.id(),o,null).expect(404);
        call("PATCH",t,m,"{\"description\":\"Description modifiée\"}").expect(200);
        assertEquals(member,(String)call("GET",t,o,null).expect(200).get("$.lastActor"));
        call("PUT","/api/me/subscription",o,"{\"plan\":\"FREE\"}").expect(200);
        call("GET",export,o,null).expect(403);
        call("PUT",t+"/assignment",o,"{\"assignedTo\":null}").expect(200);
        call("DELETE",p+"/members/"+memberId,o,null).expect(204);
        call("GET",p,m,null).expect(403);
        var extra=call("POST",p+"/tasks",o,"{\"title\":\"À effacer\"}").expect(201);
        call("DELETE",p+"/tasks/"+extra.id(),o,null).expect(204);
        call("GET",p+"/tasks/"+extra.id(),o,null).expect(404);
        call("DELETE",p,o,null).expect(204);
        assertEquals(Boolean.TRUE,call("GET",p,o,null).expect(200).get("$.archived"));
        call("PATCH",p,o,"{\"name\":\"Modification interdite\"}").expect(409).code("PROJECT_ARCHIVED");
        call("GET","/api/projects?archived=true",o,null).expect(200);
    }
    @Test void openApiAvailable() throws Exception {
        var doc=call("GET","/v3/api-docs",null,null).expect(200);
        assertTrue(doc.body.contains("bearerAuth"));assertTrue(doc.body.contains("/api/auth/login"));
        call("GET","/swagger-ui/index.html",null,null).expect(200);
    }
}

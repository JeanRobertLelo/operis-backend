package fr.jrlelo.operis.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.time.Instant;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    public record ErrorResponse(Instant timestamp,int status,String code,String message,String path,Map<String,String> errors){}
    private ResponseEntity<ErrorResponse> response(HttpStatus status,String code,String message,HttpServletRequest request,Map<String,String> errors){
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(new ErrorResponse(Instant.now(),status.value(),code,message,request.getRequestURI(),errors));
    }
    @ExceptionHandler(ApiException.class)
    ResponseEntity<ErrorResponse> business(ApiException ex,HttpServletRequest request){
        return response(ex.getStatus(),ex.getCode(),ex.getMessage(),request,Map.of());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex,HttpServletRequest request){
        Map<String,String> errors=new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e->errors.putIfAbsent(e.getField(),e.getDefaultMessage()));
        return response(HttpStatus.BAD_REQUEST,"VALIDATION_ERROR","Données invalides",request,errors);
    }
    @ExceptionHandler({HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class,
                       MissingServletRequestParameterException.class,ConstraintViolationException.class,
                       HandlerMethodValidationException.class})
    ResponseEntity<ErrorResponse> invalid(Exception ex,HttpServletRequest request){
        return response(HttpStatus.BAD_REQUEST,"INVALID_REQUEST","Paramètres ou contenu de requête invalides",request,Map.of());
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorResponse> constraint(DataIntegrityViolationException ex,HttpServletRequest request){
        return response(HttpStatus.CONFLICT,"DATA_CONFLICT","L'opération viole une contrainte de données",request,Map.of());
    }
}

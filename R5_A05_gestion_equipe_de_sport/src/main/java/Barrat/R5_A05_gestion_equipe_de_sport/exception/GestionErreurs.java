package Barrat.R5_A05_gestion_equipe_de_sport.exception;

import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import Barrat.R5_A05_gestion_equipe_de_sport.model.EnumValue;

import java.util.Objects;
import tools.jackson.databind.exc.InvalidFormatException;



@RestControllerAdvice
public class GestionErreurs {
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException e) {
	    String message = e.getBindingResult().getFieldErrors().stream()
	            .map(f -> f.getDefaultMessage())
	            .collect(Collectors.joining(" | "));
	    return reponse(HttpStatus.BAD_REQUEST, message);
	}
	
	@ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> invalide(HttpMessageNotReadableException e) {
        if (e.getCause() instanceof InvalidFormatException ife
                ) {

            String champ = ife.getPath().stream()
                    .map(ref -> ref.getPropertyName())
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("."));
            
            if (ife.getTargetType() != null
                && ife.getTargetType().isEnum()) {
            	String valeurs = Arrays.stream(ife.getTargetType().getEnumConstants())
                        .map(c -> c instanceof EnumValue el ? el.getValue() : c.toString())
                        .collect(Collectors.joining(", "));

                return reponse(HttpStatus.BAD_REQUEST,
                        "Valeur '" + ife.getValue() + "' invalide pour le champ '" + champ
                        + "'. Valeurs acceptées : " + valeurs);
            }
            return reponse(HttpStatus.BAD_REQUEST,
                    "Valeur '" + ife.getValue() + "' invalide pour le champ '" + champ
                    + "'. (type attendu : " + ife.getTargetType().getSimpleName() + ")");
        }
        return reponse(HttpStatus.BAD_REQUEST, "Corps de requête invalide");
    }
    


	@ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<Map<String, Object>> introuvable(RessourceIntrouvableException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(RessourceConflictException.class)
    public ResponseEntity<Map<String, Object>> conflit(RessourceConflictException e) {
        return reponse(HttpStatus.CONFLICT, e.getMessage());
    }
    
    @ExceptionHandler(RequeteInvalideException.class)
    public ResponseEntity<Map<String, Object>> invalide(RequeteInvalideException e) {
        return reponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }
    
    @ExceptionHandler(InvalidFormatException.class)
    public ResponseEntity<Map<String, Object>> invalide(InvalidFormatException e) {
        return reponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }
    
    private ResponseEntity<Map<String, Object>> reponse(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message != null ? message : status.getReasonPhrase());
        return ResponseEntity.status(status).body(body);
    }
}

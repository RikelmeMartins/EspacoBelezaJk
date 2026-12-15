package br.com.espacobelezajk.backend.config;

import br.com.espacobelezajk.backend.dto.ErroResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class TratadorDeErros {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException e) {
        Map<String, String> detalhes = new LinkedHashMap<>();
        for (FieldError campo : e.getBindingResult().getFieldErrors()) {
            detalhes.putIfAbsent(campo.getField(), campo.getDefaultMessage());
        }
        return ResponseEntity.badRequest().body(new ErroResponse("Dados inválidos.", detalhes));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErroResponse> regraDeNegocio(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(new ErroResponse(e.getReason()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErroResponse> formatoInvalido(Exception e) {
        return ResponseEntity.badRequest().body(new ErroResponse("Formato dos dados inválido."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> outros(Exception e) {
        if (e instanceof ErrorResponse erroDoSpring) {
            return ResponseEntity.status(erroDoSpring.getStatusCode())
                    .body(new ErroResponse("Não foi possível atender a requisição."));
        }
        log.error("Erro inesperado", e);
        return ResponseEntity.internalServerError()
                .body(new ErroResponse("Erro interno. Tente novamente."));
    }
}
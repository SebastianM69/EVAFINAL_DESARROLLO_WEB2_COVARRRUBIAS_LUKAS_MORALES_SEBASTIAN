package cl.ipss.colecciones;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@RestControllerAdvice
class Errores {
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail conflicto() {
        return ProblemDetail.forStatusAndDetail(CONFLICT,"Revise la unicidad del álbum o número de lámina.");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail campos(MethodArgumentNotValidException e) {
        var problema=ProblemDetail.forStatusAndDetail(BAD_REQUEST,"Revise los campos indicados.");
        problema.setProperty("campos",e.getFieldErrors().stream().map(f -> f.getField()).distinct().toList());
        return problema;
    }

    @ExceptionHandler(ResponseStatusException.class)
    ProblemDetail regla(ResponseStatusException e) { return e.getBody(); }
}

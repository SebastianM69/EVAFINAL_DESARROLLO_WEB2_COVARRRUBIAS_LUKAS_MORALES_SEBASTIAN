package cl.ipss.colecciones;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import org.hibernate.validator.constraints.URL;

record DatosAlbum(
    @NotBlank @Size(max=100) String nombre,
    @NotBlank @Size(max=500) @URL(protocol="https") String imagen,
    @NotNull LocalDate lanzamiento,
    @NotNull @Min(1) @Max(5000) Integer total) {}

record DatosLamina(
    @NotNull @Min(1) @Max(5000) Integer numero,
    @NotBlank @Size(max=100) String nombre,
    @NotBlank @Size(max=40) String tipo,
    @NotNull @Min(0) @Max(9999) Integer cantidad) {}

record Lote(@NotEmpty @Size(max=200) List<@NotNull @Valid DatosLamina> laminas) {}

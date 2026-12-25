package cl.ipss.colecciones;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

/** API local. X-Actor identifica al operador declarado en las escrituras. */
@RestController
@RequestMapping("/api")
class ColeccionController {
    private final ColeccionService servicio;

    ColeccionController(ColeccionService servicio) { this.servicio=servicio; }

    private String actor(String valor) {
        if (!valor.matches("[A-Za-z0-9._-]{1,60}"))
            throw new ResponseStatusException(BAD_REQUEST,"Identificador de operador inválido.");
        return valor;
    }

    @GetMapping("/albumes")
    List<Album> listar() { return servicio.listar(); }

    @GetMapping("/albumes/{id}")
    Album album(@PathVariable long id) { return servicio.album(id); }

    @PostMapping("/albumes") @ResponseStatus(CREATED)
    Album crear(@RequestBody @Valid DatosAlbum datos,@RequestHeader("X-Actor") String usuario) {
        return servicio.guardar(null,datos,actor(usuario));
    }

    @PutMapping("/albumes/{id}")
    Album editar(@PathVariable long id,@RequestBody @Valid DatosAlbum datos,@RequestHeader("X-Actor") String usuario) {
        return servicio.guardar(id,datos,actor(usuario));
    }

    @DeleteMapping("/albumes/{id}") @ResponseStatus(NO_CONTENT)
    void borrar(@PathVariable long id,@RequestHeader("X-Actor") String usuario) {
        servicio.borrarAlbum(id,actor(usuario));
    }

    private static final String BASE="/albumes/{id}/laminas";
    private static final String ITEM=BASE+"/{clave}";

    @GetMapping(BASE)
    List<Lamina> listar(@PathVariable long id) { return servicio.listar(id); }

    @GetMapping(ITEM)
    Lamina detalle(@PathVariable long id,@PathVariable long clave) { return servicio.lamina(id,clave); }

    @PostMapping(BASE) @ResponseStatus(CREATED)
    Lamina agregar(@PathVariable long id,@RequestBody @Valid DatosLamina datos,@RequestHeader("X-Actor") String usuario) {
        return servicio.agregar(id,List.of(datos),actor(usuario)).getFirst();
    }

    @PostMapping(BASE+"/lote") @ResponseStatus(CREATED)
    List<Lamina> lote(@PathVariable long id,@RequestBody @Valid Lote datos,@RequestHeader("X-Actor") String usuario) {
        return servicio.agregar(id,datos.laminas(),actor(usuario));
    }

    @PutMapping(ITEM)
    Lamina modificar(@PathVariable long id,@PathVariable long clave,@RequestBody @Valid DatosLamina datos,
                     @RequestHeader("X-Actor") String usuario) {
        return servicio.editar(id,clave,datos,actor(usuario));
    }

    @DeleteMapping(ITEM) @ResponseStatus(NO_CONTENT)
    void eliminar(@PathVariable long id,@PathVariable long clave,@RequestHeader("X-Actor") String usuario) {
        servicio.borrar(id,clave,actor(usuario));
    }

    @GetMapping(BASE+"/faltantes")
    List<Integer> faltantes(@PathVariable long id) { return servicio.faltantes(id); }

    @GetMapping(BASE+"/repetidas")
    List<Lamina> repetidas(@PathVariable long id) { return servicio.repetidas(id); }

    @PutMapping(value=ITEM+"/foto",consumes="multipart/form-data")
    Lamina foto(@PathVariable long id,@PathVariable long clave,@RequestParam MultipartFile archivo,
                @RequestHeader("X-Actor") String usuario) {
        return servicio.adjuntar(id,clave,Imagenes.validar(archivo),actor(usuario));
    }

    @GetMapping(ITEM+"/foto")
    ResponseEntity<byte[]> descargar(@PathVariable long id,@PathVariable long clave) {
        byte[] bytes=servicio.foto(id,clave);
        return ResponseEntity.ok().contentType(bytes[0]==(byte)137?MediaType.IMAGE_PNG:MediaType.IMAGE_JPEG)
            .header("X-Content-Type-Options","nosniff").body(bytes);
    }

    @GetMapping("/auditoria")
    List<Evento> historial() { return servicio.historial(); }
}

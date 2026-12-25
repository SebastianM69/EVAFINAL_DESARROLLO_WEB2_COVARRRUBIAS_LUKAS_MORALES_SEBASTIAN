package cl.ipss.colecciones;

import java.time.Instant;
import java.util.*;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly=true)
class ColeccionService {
    private final Albumes albumes;
    private final Laminas laminas;
    private final Fotos fotos;
    private final Eventos eventos;
    private final ObjectMapper json;

    ColeccionService(Albumes a, Laminas l, Fotos f, Eventos e, ObjectMapper j) {
        albumes=a; laminas=l; fotos=f; eventos=e; json=j;
    }

    /** Captura el estado antes de modificar la entidad administrada por JPA. */
    private String estado(Object valor) {
        return valor==null ? null : json.writeValueAsString(valor);
    }

    private void registrar(String actor,String accion,String entidad,Long id,String antes,Object despues) {
        Evento e = new Evento();
        e.instante=Instant.now();
        e.actor=actor;
        e.accion=accion;
        e.entidad=entidad;
        e.registro=id;
        e.anterior=antes;
        e.posterior=estado(despues);
        eventos.save(e);
    }

    List<Evento> historial() { return eventos.findTop100ByOrderByIdDesc(); }
    List<Album> listar() { return albumes.findAll(org.springframework.data.domain.Sort.by("id")); }

    private ResponseStatusException ausente() {
        return new ResponseStatusException(NOT_FOUND,"Recurso inexistente en esta colección.");
    }

    Album album(long id) { return albumes.findById(id).orElseThrow(this::ausente); }
    private Album bloquear(long id) { return albumes.bloquear(id).orElseThrow(this::ausente); }

    @Transactional
    Album guardar(Long id, DatosAlbum datos, String actor) {
        Album a = id==null ? new Album() : bloquear(id);
        String antes = id==null ? null : estado(a);
        if (id!=null && datos.total()<a.total && laminas.existsByAlbum_IdAndNumeroGreaterThan(id,datos.total()))
            throw new ResponseStatusException(CONFLICT,"Hay láminas fuera del nuevo total.");
        a.aplicar(datos);
        albumes.saveAndFlush(a);
        registrar(actor,id==null?"CREAR":"EDITAR","ALBUM",a.id,antes,a);
        return a;
    }

    @Transactional
    void borrarAlbum(long id,String actor) {
        Album a=bloquear(id);
        for (Lamina l : laminas.findByAlbum_IdOrderByNumero(id)) eliminar(l,actor);
        registrar(actor,"ELIMINAR","ALBUM",id,estado(a),null);
        albumes.delete(a);
    }

    List<Lamina> listar(long id) {
        album(id);
        return laminas.findByAlbum_IdOrderByNumero(id);
    }

    Lamina lamina(long id,long clave) {
        return laminas.findByIdAndAlbum_Id(clave,id).orElseThrow(this::ausente);
    }

    private void validar(Album a, DatosLamina d) {
        if (d.numero()>a.total) throw new ResponseStatusException(UNPROCESSABLE_ENTITY,"Número superior al total del álbum.");
    }

    /** El lote se valida completo y se confirma en una sola transacción. */
    @Transactional
    List<Lamina> agregar(long id,List<DatosLamina> datos,String actor) {
        Album a=bloquear(id);
        Set<Integer> numeros=new HashSet<>();
        for (DatosLamina d:datos) {
            validar(a,d);
            if (!numeros.add(d.numero())) throw new ResponseStatusException(CONFLICT,"Número duplicado en el lote.");
        }
        List<Lamina> resultado=new ArrayList<>();
        for (DatosLamina d:datos) {
            Lamina l=new Lamina();
            l.album=a;
            l.aplicar(d);
            laminas.save(l);
            registrar(actor,"CREAR","LAMINA",l.id,null,l);
            resultado.add(l);
        }
        return resultado;
    }

    @Transactional
    Lamina editar(long id,long clave,DatosLamina datos,String actor) {
        validar(bloquear(id),datos);
        Lamina l=lamina(id,clave);
        String antes=estado(l);
        l.aplicar(datos);
        laminas.flush();
        registrar(actor,"EDITAR","LAMINA",clave,antes,l);
        return l;
    }

    private void eliminar(Lamina l,String actor) {
        registrar(actor,"ELIMINAR","LAMINA",l.id,estado(l),null);
        laminas.delete(l);
    }

    @Transactional
    void borrar(long id,long clave,String actor) {
        bloquear(id);
        eliminar(lamina(id,clave),actor);
    }

    /** Los espacios sin ficha y las fichas con cero copias cuentan como faltantes. */
    List<Integer> faltantes(long id) {
        int total=album(id).total;
        BitSet presentes=new BitSet(total+1);
        for (Lamina l:laminas.findByAlbum_IdAndCantidadGreaterThanOrderByNumero(id,0)) presentes.set(l.numero);
        return IntStream.rangeClosed(1,total).filter(n -> !presentes.get(n)).boxed().toList();
    }

    List<Lamina> repetidas(long id) {
        album(id);
        return laminas.findByAlbum_IdAndCantidadGreaterThanOrderByNumero(id,1);
    }

    byte[] foto(long id,long clave) {
        lamina(id,clave);
        return fotos.findById(clave).orElseThrow(this::ausente).contenido;
    }

    @Transactional
    Lamina adjuntar(long id,long clave,byte[] bytes,String actor) {
        bloquear(id);
        Lamina l=lamina(id,clave);
        String antes=estado(l);
        Foto f=new Foto();
        f.id=clave;
        f.contenido=bytes;
        fotos.save(f);
        l.huella=Imagenes.huella(bytes);
        registrar(actor,"FOTO","LAMINA",clave,antes,l);
        return l;
    }
}

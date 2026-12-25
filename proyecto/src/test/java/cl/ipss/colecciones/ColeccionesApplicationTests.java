package cl.ipss.colecciones;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ColeccionesApplicationTests {
    @Autowired ColeccionService servicio;

    private Album crear() {
        return servicio.guardar(null,new DatosAlbum("Ensayo "+java.util.UUID.randomUUID(),
                "https://example.org/portada.png",LocalDate.of(2026,2,1),5),"junit");
    }

    @Test void albumVacio() {
        assertEquals(List.of(1,2,3,4,5),servicio.faltantes(crear().id));
    }

    @Test void conteoDeEjemplares() {
        var a=crear();
        servicio.agregar(a.id,List.of(new DatosLamina(1,"Sol","Base",0),
                new DatosLamina(2,"Mar","Base",1),new DatosLamina(5,"Luna","Metal",4)),"junit");
        assertEquals(List.of(1,3,4),servicio.faltantes(a.id));
        var extras=servicio.repetidas(a.id);
        assertEquals(1,extras.size());
        assertEquals(3,extras.getFirst().getRepetidas());
    }

    @Test void aislamientoEntreAlbumes() {
        var a=crear();
        var b=crear();
        var l=servicio.agregar(a.id,List.of(new DatosLamina(1,"Sol","Base",1)),"junit").getFirst();
        assertThrows(ResponseStatusException.class,()->servicio.lamina(b.id,l.id));
    }

    @Test void limiteSuperior() {
        var a=crear();
        assertThrows(ResponseStatusException.class,()->servicio.agregar(a.id,
                List.of(new DatosLamina(6,"Sol","Base",1)),"junit"));
    }

    @Test void duplicadoInterno() {
        var a=crear();
        var d=new DatosLamina(1,"Sol","Base",1);
        assertThrows(ResponseStatusException.class,()->servicio.agregar(a.id,List.of(d,d),"junit"));
    }
}

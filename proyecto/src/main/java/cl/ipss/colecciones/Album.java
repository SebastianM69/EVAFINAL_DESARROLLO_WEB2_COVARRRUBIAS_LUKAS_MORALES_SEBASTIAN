package cl.ipss.colecciones;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
class Album {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String nombre, imagen;
    public LocalDate lanzamiento;
    public int total;

    void aplicar(DatosAlbum datos) {
        nombre = datos.nombre().strip();
        imagen = datos.imagen();
        lanzamiento = datos.lanzamiento();
        total = datos.total();
    }
}

package cl.ipss.colecciones;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
class Lamina {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional=false, fetch=FetchType.EAGER) @JsonIgnore Album album;
    public String nombre, tipo, huella;
    public int numero, cantidad;

    public Long getAlbumId() { return album.id; }
    public int getRepetidas() { return Math.max(0, cantidad - 1); }

    void aplicar(DatosLamina datos) {
        numero = datos.numero();
        nombre = datos.nombre().strip();
        tipo = datos.tipo().strip();
        cantidad = datos.cantidad();
    }
}

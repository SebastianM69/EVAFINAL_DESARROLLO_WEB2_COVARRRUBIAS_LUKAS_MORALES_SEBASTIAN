package cl.ipss.colecciones;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
class Evento {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public Instant instante;
    public String actor, accion, entidad;
    public Long registro;
    @Column(columnDefinition="TEXT") public String anterior, posterior;
}

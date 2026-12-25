package cl.ipss.colecciones;

import jakarta.persistence.*;

/** Clave compartida con la lámina para leer el binario solo bajo demanda. */
@Entity
class Foto {
    @Id Long id;
    @Lob @Column(columnDefinition="MEDIUMBLOB") byte[] contenido;
}

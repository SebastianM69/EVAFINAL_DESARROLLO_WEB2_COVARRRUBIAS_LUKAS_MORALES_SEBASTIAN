package cl.ipss.colecciones;

import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;

interface Albumes extends JpaRepository<Album,Long> {
    // Las escrituras del mismo álbum se ordenan antes de validar su numeración.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Album a where a.id = ?1")
    Optional<Album> bloquear(Long id);
}

interface Laminas extends JpaRepository<Lamina,Long> {
    List<Lamina> findByAlbum_IdOrderByNumero(Long id);
    List<Lamina> findByAlbum_IdAndCantidadGreaterThanOrderByNumero(Long id,int cantidad);
    Optional<Lamina> findByIdAndAlbum_Id(Long id, Long albumId);
    boolean existsByAlbum_IdAndNumeroGreaterThan(Long id, int total);
}

interface Fotos extends JpaRepository<Foto,Long> {}
interface Eventos extends JpaRepository<Evento,Long> {
    List<Evento> findTop100ByOrderByIdDesc();
}

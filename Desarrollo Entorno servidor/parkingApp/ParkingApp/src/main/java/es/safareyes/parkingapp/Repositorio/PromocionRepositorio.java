
package es.safareyes.parkingapp.Repositorio;

import es.safareyes.parkingapp.Modelos.Promocion;
import es.safareyes.parkingapp.dtos.promocionesDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PromocionRepositorio extends JpaRepository<Promocion, Integer> {

    // Catálogo de promociones
    @Query(
            nativeQuery = true,
            value = "SELECT p.id, p.nombre, p.tipo, p.min_descuento " +
                    "FROM parkingapp.promocion p " +
                    "ORDER BY p.nombre"
    )
    List<promocionesDTO> catalogoPromociones();
}

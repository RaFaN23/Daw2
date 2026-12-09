
package es.safareyes.parkingapp.Repositorio;

import es.safareyes.parkingapp.Modelos.Usuarios;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepositorio extends JpaRepository<Usuarios, Integer> {

    Optional<Usuarios> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<Usuarios> findByIdEquals(Integer id);
}

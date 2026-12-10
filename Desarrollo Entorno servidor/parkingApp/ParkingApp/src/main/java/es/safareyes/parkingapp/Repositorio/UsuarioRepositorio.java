package es.safareyes.parkingapp.Repositorio;

import es.safareyes.parkingapp.Modelos.Usuarios;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepositorio extends JpaRepository<Usuarios, Integer> {

    // Lo usa el login: el email es el identificador con el que se inicia sesión
    Optional<Usuarios> findByEmailIgnoreCase(String email);

    // Lo usa el registro para avisar antes de chocar con el UNIQUE de la tabla
    boolean existsByEmailIgnoreCase(String email);

    List<Usuarios> findByIdEquals(Integer id);
}

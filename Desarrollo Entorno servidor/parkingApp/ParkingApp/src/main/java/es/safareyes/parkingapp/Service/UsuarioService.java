
package es.safareyes.parkingapp.Service;

import es.safareyes.parkingapp.Modelos.Abonado;
import es.safareyes.parkingapp.Modelos.Rol;
import es.safareyes.parkingapp.Modelos.Usuarios;
import es.safareyes.parkingapp.Repositorio.AbonadoRepositorio;
import es.safareyes.parkingapp.Repositorio.UsuarioRepositorio;
import es.safareyes.parkingapp.dtos.registroRequestDTO;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepositorio usuarioRepositorio;
    private final AbonadoRepositorio abonadoRepositorio;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void registrar(registroRequestDTO datos) {

        String email = datos.email().trim();
        String matricula = datos.matricula().trim().toUpperCase();

        // Comprobar si el correo ya está registrado
        if (usuarioRepositorio.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este email ya está registrado"
            );
        }

        // Comprobar si la matrícula tiene un abono vigente
        LocalDate hoy = LocalDate.now();

        if (abonadoRepositorio.buscarAbonadoVigente(matricula, hoy).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta matrícula ya tiene un abono vigente"
            );
        }

        // Crear el abonado
        Abonado abonado = new Abonado();

        abonado.setMatricula(matricula);
        abonado.setFechaIni(hoy);
        abonado.setFechaFin(hoy.plusYears(1));

        abonado = abonadoRepositorio.save(abonado);

        // Crear el usuario
        Usuarios usuario = new Usuarios();

        usuario.setNombre(datos.nombre().trim());
        usuario.setEmail(email);
        usuario.setContrasenya(passwordEncoder.encode(datos.password()));
        usuario.setRol(Rol.ABONADO);
        usuario.setActivo(true);
        usuario.setFechaAlta(LocalDateTime.now());

        // Relacionar el usuario con su abonado
        usuario.setAbonados(List.of(abonado));

        usuarioRepositorio.save(usuario);
    }
}

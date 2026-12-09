
package es.safareyes.parkingapp.controllers;

import es.safareyes.parkingapp.Service.UsuarioService;
import es.safareyes.parkingapp.dtos.LoginRequest;
import es.safareyes.parkingapp.dtos.TokenResponse;
import es.safareyes.parkingapp.dtos.registroRequestDTO;
import es.safareyes.parkingapp.dtos.registroRespuestaDTO;
import es.safareyes.parkingapp.security.JwtService;
import es.safareyes.parkingapp.security.UsuarioDetails;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;

    // Inicio de sesión
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest peticion) {

        Authentication autenticacion = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        peticion.email(),
                        peticion.password()
                )
        );

        UsuarioDetails detalles = (UsuarioDetails) autenticacion.getPrincipal();

        return new TokenResponse(
                jwtService.generar(detalles),
                "Bearer",
                jwtService.getSegundosDeVida(),
                detalles.usuario().getNombre(),
                detalles.usuario().getRol().name()
        );
    }

    // Registro de abonados
    @PostMapping("/registro")
    public ResponseEntity<registroRespuestaDTO> registro(
            @Valid @RequestBody registroRequestDTO datos) {

        usuarioService.registrar(datos);

        registroRespuestaDTO respuesta = new registroRespuestaDTO(
                "La cuenta se ha creado correctamente"
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }
}

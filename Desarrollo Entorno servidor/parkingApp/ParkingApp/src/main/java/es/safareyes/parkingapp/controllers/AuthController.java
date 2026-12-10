package es.safareyes.parkingapp.controllers;

import es.safareyes.parkingapp.Service.UsuarioService;
import es.safareyes.parkingapp.dtos.LoginRequest;
import es.safareyes.parkingapp.dtos.RegistroRequest;
import es.safareyes.parkingapp.dtos.TokenResponse;
import es.safareyes.parkingapp.dtos.UsuarioRespuesta;
import es.safareyes.parkingapp.security.JwtService;
import es.safareyes.parkingapp.security.UsuarioDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest peticion) {
        Authentication autenticacion = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        peticion.email(), peticion.password()));

        UsuarioDetails detalles = (UsuarioDetails) autenticacion.getPrincipal();

        return new TokenResponse(
                jwtService.generar(detalles),
                "Bearer",
                jwtService.getSegundosDeVida(),
                detalles.usuario().getNombre(),
                detalles.usuario().getRol().name());
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioRespuesta registro(@Valid @RequestBody RegistroRequest peticion) {
        return usuarioService.registrar(peticion);
    }
}

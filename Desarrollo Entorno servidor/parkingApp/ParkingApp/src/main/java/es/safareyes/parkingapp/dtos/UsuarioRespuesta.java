package es.safareyes.parkingapp.dtos;

public record UsuarioRespuesta(
        Integer id,
        String nombre,
        String email,
        String rol) {}

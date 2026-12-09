package es.safareyes.parkingapp.dtos;

public record TokenResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        String nombre,
        String rol) {}

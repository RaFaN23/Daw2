
package es.safareyes.parkingapp.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record registroRequestDTO(

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
        String password,

        @NotBlank(message = "La matrícula es obligatoria")
        @Pattern(
                regexp = "(?i)^[0-9]{4}[BCDFGHJKLMNPRSTVWXYZ]{3}$",
                message = "La matrícula no tiene un formato válido"
        )
        String matricula

) {}

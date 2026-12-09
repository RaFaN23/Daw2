package es.safareyes.parkingapp.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class altaAbonadoDTO {

    @NotBlank(message = "La matrícula es obligatoria")
    @Pattern(
            regexp = "(?i)^[0-9]{4}[BCDFGHJKLMNPRSTVWXYZ]{3}$",
            message = "La matrícula no tiene un formato válido"
    )
    private String matricula;

    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate fechaIni;

    @NotNull(message = "La fecha de fin es obligatoria")
    private LocalDate fechaFin;
}
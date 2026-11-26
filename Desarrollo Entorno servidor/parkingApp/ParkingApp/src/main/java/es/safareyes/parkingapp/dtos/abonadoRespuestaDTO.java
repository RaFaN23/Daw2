package es.safareyes.parkingapp.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class abonadoRespuestaDTO {

    private Integer id;
    private String matricula;
    private LocalDate fechaIni;
    private LocalDate fechaFin;
}
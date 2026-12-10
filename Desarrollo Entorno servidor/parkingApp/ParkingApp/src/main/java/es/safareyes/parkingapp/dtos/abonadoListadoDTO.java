package es.safareyes.parkingapp.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class abonadoListadoDTO {

    private Integer id;
    private String matricula;
    private LocalDate fechaIni;
    private LocalDate fechaFin;
    private List<String> titulares;
}

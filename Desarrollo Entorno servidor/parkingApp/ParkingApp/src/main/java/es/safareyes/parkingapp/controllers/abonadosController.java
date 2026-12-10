package es.safareyes.parkingapp.controllers;

import es.safareyes.parkingapp.Modelos.Abonado;
import es.safareyes.parkingapp.Service.abonadiService;
import es.safareyes.parkingapp.dtos.abonadoListadoDTO;
import es.safareyes.parkingapp.dtos.altaAbonadoDTO;
import es.safareyes.parkingapp.dtos.abonadoRespuestaDTO;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/abonados")
public class abonadosController {

    @Autowired
    private abonadiService abonadoService;
    // Listado de abonados (solo ADMIN, lo exige SecurityConfig)
    @GetMapping
    public List<abonadoListadoDTO> listar() {
        return abonadoService.listar();
    }

    //Alta del abonado
    @PostMapping
    public ResponseEntity<abonadoRespuestaDTO> altaAbonado(
            @Valid @RequestBody altaAbonadoDTO datos) {

        Abonado abonado = abonadoService.altaAbonado(datos);

        abonadoRespuestaDTO respuesta = new abonadoRespuestaDTO(
                abonado.getId(),
                abonado.getMatricula(),
                abonado.getFechaIni(),
                abonado.getFechaFin()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }
}
package es.safareyes.parkingapp.controllers;

import es.safareyes.parkingapp.Modelos.Abonado;
import es.safareyes.parkingapp.Service.abonadiService;
import es.safareyes.parkingapp.dtos.altaAbonadoDTO;
import es.safareyes.parkingapp.dtos.abonadoRespuestaDTO;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/abonados")
public class abonadosController {

    @Autowired
    private abonadiService abonadoService;

    // POST /api/v1/abonados
    @PostMapping
    public ResponseEntity<abonadoRespuestaDTO> altaAbonado(
            @Valid @RequestBody altaAbonadoDTO datos) {

        // Llamar al servicio para guardar el abonado
        Abonado abonado = abonadoService.altaAbonado(datos);

        // Crear el DTO de respuesta
        abonadoRespuestaDTO respuesta = new abonadoRespuestaDTO(
                abonado.getId(),
                abonado.getMatricula(),
                abonado.getFechaIni(),
                abonado.getFechaFin()
        );

        // Devolver HTTP 201 CREATED
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }
}
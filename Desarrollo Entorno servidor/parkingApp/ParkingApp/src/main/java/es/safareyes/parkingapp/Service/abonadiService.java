package es.safareyes.parkingapp.Service;

import es.safareyes.parkingapp.Modelos.Abonado;
import es.safareyes.parkingapp.Repositorio.AbonadoRepositorio;
import es.safareyes.parkingapp.dtos.altaAbonadoDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class abonadiService {

    @Autowired
    private AbonadoRepositorio abonadoRepositorio;


    // Dar de alta un abonado
    @Transactional
    public Abonado altaAbonado(altaAbonadoDTO datos) {

        // Comprobar que la fecha de inicio no sea posterior a la fecha de fin
        if (datos.getFechaIni().isAfter(datos.getFechaFin())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha de inicio no puede ser posterior a la fecha de fin"
            );
        }

        // Crear el abonado
        Abonado abonado = new Abonado();

        // Guardar los datos recibidos
        abonado.setMatricula(datos.getMatricula().trim().toUpperCase());
        abonado.setFechaIni(datos.getFechaIni());
        abonado.setFechaFin(datos.getFechaFin());

        // Guardar el abonado en la base de datos
        return abonadoRepositorio.save(abonado);
    }
}
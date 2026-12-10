package es.safareyes.parkingapp.Service;

import es.safareyes.parkingapp.Modelos.Abonado;
import es.safareyes.parkingapp.Repositorio.AbonadoRepositorio;
import es.safareyes.parkingapp.dtos.abonadoListadoDTO;
import es.safareyes.parkingapp.dtos.altaAbonadoDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class abonadiService {

    @Autowired
    private AbonadoRepositorio abonadoRepositorio;


    // Dar de alta un abonado
    @Transactional
    public Abonado altaAbonado(altaAbonadoDTO datos) {

        if (datos.getFechaIni().isAfter(datos.getFechaFin())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha de inicio no puede ser posterior a la fecha de fin"
            );
        }

        Abonado abonado = new Abonado();

        abonado.setMatricula(datos.getMatricula().trim().toUpperCase());
        abonado.setFechaIni(datos.getFechaIni());
        abonado.setFechaFin(datos.getFechaFin());

        return abonadoRepositorio.save(abonado);
    }


    // Listado de abonados con el nombre de sus titulares
    @Transactional(readOnly = true)
    public List<abonadoListadoDTO> listar() {
        return abonadoRepositorio.listarConTitulares().stream()
                .map(a -> new abonadoListadoDTO(
                        a.getId(),
                        a.getMatricula(),
                        a.getFechaIni(),
                        a.getFechaFin(),
                        a.getUsuarios().stream()
                                .map(u -> u.getNombre())
                                .toList()))
                .toList();
    }
}

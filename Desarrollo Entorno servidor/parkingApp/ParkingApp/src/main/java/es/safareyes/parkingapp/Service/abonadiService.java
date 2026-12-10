package es.safareyes.parkingapp.Service;

import es.safareyes.parkingapp.Modelos.Abonado;
import es.safareyes.parkingapp.Repositorio.AbonadoRepositorio;
import es.safareyes.parkingapp.dtos.altaAbonadoDTO;
import es.safareyes.parkingapp.dtos.abonadoRespuestaDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class abonadiService {

    @Autowired
    private AbonadoRepositorio abonadoRepositorio;



    // Listar abonados para el panel de administración
    public List<abonadoRespuestaDTO> listarAbonados() {
        List<Abonado> abonados = abonadoRepositorio.findAll();
        List<abonadoRespuestaDTO> respuesta = new ArrayList<>();

        for (Abonado abonado : abonados) {
            respuesta.add(new abonadoRespuestaDTO(
                    abonado.getId(),
                    abonado.getMatricula(),
                    abonado.getFechaIni(),
                    abonado.getFechaFin()
            ));
        }

        return respuesta;
    }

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
}
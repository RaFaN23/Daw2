package es.safareyes.parkingapp.Service;

import es.safareyes.parkingapp.Modelos.Plaza;
import es.safareyes.parkingapp.Repositorio.PlazaRepositorio;
import es.safareyes.parkingapp.converter.PlazaMapper;
import es.safareyes.parkingapp.converter.plazaLibresMapper;
import es.safareyes.parkingapp.dtos.PlazaDTO;
import es.safareyes.parkingapp.dtos.ocupacionPlanta;
import es.safareyes.parkingapp.dtos.plazasLibres;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.math.BigDecimal;

@Service
public class plazaService {

    @Autowired
    private PlazaRepositorio plazaRepositorio;

    @Autowired
    private PlazaMapper plazaMapper;


    // Obtener todas las plazas con filtros
    public Page<PlazaDTO> listar(Integer planta, String tipo, String estado, Pageable pageable) {
        return plazaRepositorio.buscarPlazasFiltradas(planta, tipo, estado, pageable)
                .map(plaza -> plazaMapper.toDTO(plaza));
    }


    // Obtener todas las plazas libres por planta y tipo
    public List<plazasLibres> listarLibres(Integer planta, String tipo) {
        return plazaRepositorio.plazasLibresPorPlantas(planta, tipo);
    }


    //Ocupacion planta
    public List<ocupacionPlanta> ocupacionPlanta() {
        List<Object[]> filas = plazaRepositorio.ocupacionPorPlanta();
        return filas.stream().map(fila -> new ocupacionPlanta(
                ((Number) fila[0]).intValue(),
                ((Number) fila[1]).longValue(),
                ((Number) fila[2]).longValue(),
                fila[3] == null ? BigDecimal.ZERO : new BigDecimal(fila[3].toString()),
                fila[4] == null ? BigDecimal.ZERO : new BigDecimal(fila[4].toString())
        )).toList();
    }


    //Añadir plaza
    public Plaza guardarPlaza(Plaza plaza) {
        return plazaRepositorio.save(plaza);
    }


    // Bloquear o desbloquear una plaza
    @Transactional
    public Plaza cambiarEstado(Integer id, String estadoNuevo) {

        Plaza plaza = plazaRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe esa plaza"
                ));

        if (estadoNuevo == null ||
                (!estadoNuevo.equalsIgnoreCase("libre") &&
                        !estadoNuevo.equalsIgnoreCase("bloqueada"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El estado debe ser libre o bloqueada"
            );
        }

        if (plaza.getEstado().equalsIgnoreCase("ocupada")) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede modificar una plaza ocupada"
            );
        }

        plaza.setEstado(estadoNuevo.toLowerCase());

        return plazaRepositorio.save(plaza);
    }


}

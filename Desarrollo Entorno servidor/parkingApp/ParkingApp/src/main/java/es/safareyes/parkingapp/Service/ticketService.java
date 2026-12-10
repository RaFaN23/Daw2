package es.safareyes.parkingapp.Service;

import es.safareyes.parkingapp.Modelos.*;
import es.safareyes.parkingapp.Repositorio.*;
import es.safareyes.parkingapp.dtos.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ticketService {

    @Autowired
    private AbonadoRepositorio abonadoRepositorio;

    @Autowired
    private TicketsRepositorio ticketsRepositorio;

    @Autowired
    private DescuentoRepositorio descuentoRepositorio;

    @Autowired
    private PlazaRepositorio plazaRepositorio;

    @Autowired
    private TarifaRepositorio tarifaRepositorio;

    @Autowired
    private PromocionRepositorio promocionRepositorio;


    // Buscar importe por matrícula
    public Optional<importeTicket> obtenerImporteActual(String matricula) {

        return ticketsRepositorio.obtenerImporteActual(matricula);
    }


    // Lista de tickets con filtros
    public Page<listadoTickets> listarTickets(
            String estado,
            String matricula,
            LocalDateTime desde,
            LocalDateTime hasta,
            Integer idUsuario,
            Pageable pageable) {

        return ticketsRepositorio.listarTickets(
                estado, matricula, desde, hasta, idUsuario, pageable
        );
    }


    // Recaudación por día
    public List<recaudacionDia> recaudacionPorDia(
            LocalDateTime desde,
            LocalDateTime hasta) {

        List<Object[]> filas = ticketsRepositorio.recaudacionPorDia(desde, hasta);
        return filas.stream().map(fila -> new recaudacionDia(
                fila[0] instanceof Date fecha ? fecha.toLocalDate() : ((java.time.LocalDate) fila[0]),
                ((Number) fila[1]).longValue(),
                fila[2] == null ? BigDecimal.ZERO : new BigDecimal(fila[2].toString())
        )).toList();
    }


    // Consultar detalle de un ticket con sus descuentos
    public Optional<detalleTicket> obtenerDetalleTicket(
            Integer id,
            Integer idUsuario) {

        Optional<detalleTicketBase> ticketBase =
                ticketsRepositorio.detalleTicketBase(id, idUsuario);

        if (ticketBase.isEmpty()) {
            return Optional.empty();
        }

        detalleTicketBase ticket = ticketBase.get();

        List<descuentoDTO> descuentos =
                descuentoRepositorio.buscarDescuentosPorTicket(id);

        detalleTicket detalle = new detalleTicket(
                ticket.getId(),
                ticket.getMatricula(),
                ticket.getHoraEntrada(),
                ticket.getHoraSalida(),
                ticket.getEstado(),
                ticket.getMinutos(),
                ticket.getNumeroPlaza(),
                ticket.getPlanta(),
                ticket.getMinCortesia(),
                ticket.getPrecioPorMin(),
                descuentos,
                ticket.getDescuento(),
                ticket.getImporteDescuento(),
                ticket.getImporte()
        );

        return Optional.of(detalle);
    }


    // Registrar entrada de un vehículo
    @Transactional
    public entradaTicketRespuestaDTO registrarEntrada(
            entradaTicketDTO datos) {

        String matricula = datos.getMatricula().trim().toUpperCase();

        if (ticketsRepositorio.existsByMatriculaAndEstado(matricula, "ACTIVO")) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta matrícula ya tiene un ticket activo"
            );
        }

        String tipo = datos.getTipoPlaza();

        if (tipo == null || tipo.isBlank()) {
            tipo = "normal";
        }

        tipo = tipo.trim().toLowerCase();

        if (!tipo.equals("normal") &&
                !tipo.equals("movilidad reducida") &&
                !tipo.equals("cargador electrico")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de plaza no es válido"
            );
        }


        LocalDateTime horaEntrada = LocalDateTime.now();


        List<Plaza> plazas = plazaRepositorio.buscarPrimeraPlazaLibre(
                tipo,
                PageRequest.of(0, 1)
        );

        if (plazas.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "No hay plazas libres de ese tipo"
            );
        }

        Plaza plaza = plazas.get(0);


        Tarifa tarifa = tarifaRepositorio
                .findFirstByFechaAplicaLessThanEqualOrderByFechaAplicaDesc(
                        horaEntrada.toLocalDate()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "No existe ninguna tarifa vigente"
                ));


        plaza.setEstado("ocupada");
        plazaRepositorio.save(plaza);


        Tickets ticket = new Tickets();

        ticket.setMatricula(matricula);
        ticket.setHoraEntrada(horaEntrada);
        ticket.setEstado("ACTIVO");
        ticket.setMinutos(0);
        ticket.setDescuento(BigDecimal.ZERO);
        ticket.setImporteDescuento(BigDecimal.ZERO);
        ticket.setImporte(BigDecimal.ZERO);
        ticket.setPlaza(plaza);
        ticket.setTarifa(tarifa);


        Abonado abonado = abonadoRepositorio.buscarAbonadoVigente(
                matricula,
                horaEntrada.toLocalDate()
        ).orElse(null);

        ticket.setAbonado(abonado);


        Tickets ticketGuardado = ticketsRepositorio.save(ticket);


        return new entradaTicketRespuestaDTO(
                ticketGuardado.getId(),
                ticketGuardado.getMatricula(),
                ticketGuardado.getHoraEntrada(),
                ticketGuardado.getEstado(),
                ticketGuardado.getPlaza().getNumero(),
                ticketGuardado.getPlaza().getPlanta(),
                ticketGuardado.getPlaza().getTipo(),
                ticketGuardado.getTarifa().getId()
        );
    }


    // Aplicar una promoción manual a un ticket
    @Transactional
    public descuentoAplicadoDTO aplicarDescuento(
            Integer idTicket,
            aplicarDescuentoDTO datos) {

        Tickets ticket = ticketsRepositorio.buscarPorIdBloqueado(idTicket)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe el ticket"
                ));

        if (!ticket.getEstado().equals("ACTIVO")) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se pueden aplicar descuentos a un ticket que no está activo"
            );
        }


        Promocion promocion = promocionRepositorio.findById(datos.getIdPromocion())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe la promoción"
                ));


        if (descuentoRepositorio.existsByTicketIdAndPromocionId(
                idTicket, datos.getIdPromocion())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta promoción ya se ha aplicado a este ticket"
            );
        }


        Long minutosActuales =
                descuentoRepositorio.sumarMinutosDescuento(idTicket);


        Integer minutosPromocion = promocion.getMinDescuento();

        if (minutosActuales + minutosPromocion > 180) {

            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "El descuento no puede superar los 180 minutos por ticket"
            );
        }


        LocalDateTime fecha = LocalDateTime.now();

        Descuento descuento = new Descuento();

        descuento.setTicket(ticket);
        descuento.setPromocion(promocion);
        descuento.setMinutosAplicados(minutosPromocion);
        descuento.setFechaAplicacion(fecha);

        descuentoRepositorio.save(descuento);


        Integer totalMinutos = minutosActuales.intValue() + minutosPromocion;


        return new descuentoAplicadoDTO(
                ticket.getId(),
                promocion.getId(),
                promocion.getNombre(),
                minutosPromocion,
                totalMinutos,
                fecha
        );
    }


    // Pagar un ticket
    @Transactional
    public pagoTicketRespuestaDTO pagarTicket(pagarTicketDTO datos) {

        String matricula = datos.getMatricula().trim().toUpperCase();


        Tickets ticket = ticketsRepositorio.buscarTicketActivoBloqueado(matricula)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe un ticket activo para esta matrícula"
                ));


        LocalDateTime horaSalida = LocalDateTime.now();


        long segundos = java.time.Duration.between(
                ticket.getHoraEntrada(),
                horaSalida
        ).getSeconds();

        Integer minutos = (int) Math.ceil(segundos / 60.0);


        Long minutosDescuento = descuentoRepositorio.sumarMinutosDescuento(
                ticket.getId()
        );


        boolean esAbonado = ticket.getAbonado() != null
                && !horaSalida.toLocalDate().isBefore(ticket.getAbonado().getFechaIni())
                && !horaSalida.toLocalDate().isAfter(ticket.getAbonado().getFechaFin());


        BigDecimal importe = BigDecimal.ZERO;
        BigDecimal importeDescuento = BigDecimal.ZERO;


        if (!esAbonado) {

            BigDecimal importeSinPromociones = calcularImporte(
                    minutos,
                    0,
                    ticket.getTarifa()
            );


            importe = calcularImporte(
                    minutos,
                    minutosDescuento.intValue(),
                    ticket.getTarifa()
            );


            importeDescuento = importeSinPromociones.subtract(importe);

            if (importeDescuento.compareTo(BigDecimal.ZERO) < 0) {
                importeDescuento = BigDecimal.ZERO;
            }
        }


        ticket.setHoraSalida(horaSalida);
        ticket.setMinutos(minutos);
        ticket.setDescuento(BigDecimal.valueOf(minutosDescuento));
        ticket.setImporteDescuento(importeDescuento);
        ticket.setImporte(importe);
        ticket.setEstado("PAGADO");


        Plaza plaza = ticket.getPlaza();
        plaza.setEstado("libre");

        plazaRepositorio.save(plaza);
        ticketsRepositorio.save(ticket);


        return new pagoTicketRespuestaDTO(
                ticket.getId(),
                ticket.getMatricula(),
                ticket.getHoraEntrada(),
                ticket.getHoraSalida(),
                ticket.getEstado(),
                ticket.getMinutos(),
                ticket.getDescuento(),
                ticket.getImporteDescuento(),
                ticket.getImporte(),
                ticket.getPlaza().getNumero(),
                esAbonado
        );
    }


    private BigDecimal calcularImporte(
            Integer minutos,
            Integer minutosPromocion,
            Tarifa tarifa) {

        Integer minutosRestantes = Math.max(
                0, minutos - minutosPromocion
        );


        Integer minutosFacturables = Math.max(
                0, minutosRestantes - tarifa.getMinCortesia()
        );


        if (minutosFacturables == 0) {
            return BigDecimal.ZERO;
        }


        BigDecimal importe = tarifa.getPrecioPorMin()
                .multiply(BigDecimal.valueOf(minutosFacturables));


        Integer bloques24Horas = (int) Math.ceil(minutos / 1440.0);


        BigDecimal importeMaximo = tarifa.getTopeMaximo()
                .multiply(BigDecimal.valueOf(bloques24Horas));


        importe = importe.min(importeMaximo);


        return importe.setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
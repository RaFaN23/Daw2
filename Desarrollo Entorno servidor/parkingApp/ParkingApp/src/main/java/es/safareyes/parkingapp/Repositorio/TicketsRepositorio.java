package es.safareyes.parkingapp.Repositorio;

import es.safareyes.parkingapp.Modelos.Tickets;
import es.safareyes.parkingapp.dtos.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketsRepositorio extends JpaRepository<Tickets, Integer> {

    @Query(
            value = "SELECT " +
                    "t.matricula AS matricula, " +
                    "CAST(CEIL(EXTRACT(EPOCH FROM (CURRENT_TIMESTAMP - t.hora_entrada)) / 60) AS INTEGER) AS minutos, " +
                    "CAST(GREATEST(0, LEAST(" +
                    "((CEIL(EXTRACT(EPOCH FROM (CURRENT_TIMESTAMP - t.hora_entrada)) / 60) - tr.min_cortesia) * tr.precio_por_min), " +
                    "(tr.tope_maximo * CEIL(" +
                    "CEIL(EXTRACT(EPOCH FROM (CURRENT_TIMESTAMP - t.hora_entrada)) / 60) / 1440.0" +
                    "))" +
                    ")) AS NUMERIC(8,2)) AS importe " +
                    "FROM parkingapp.tickets t " +
                    "JOIN parkingapp.tarifa tr ON tr.id = t.id_tarifa " +
                    "WHERE t.matricula = :matricula " +
                    "AND t.estado = 'ACTIVO'",
            nativeQuery = true
    )
    Optional<importeTicket> obtenerImporteActual(
            @Param("matricula") String matricula);

    //Importe actual de la matricual

    @Query(
            value = "SELECT new es.safareyes.parkingapp.dtos.listadoTickets(" +
                    "t.id, t.matricula, t.horaEntrada, t.horaSalida, " +
                    "t.estado, t.minutos, t.importe, p.numero) " +
                    "FROM Tickets t " +
                    "JOIN t.plaza p " +
                    "WHERE t.estado = COALESCE(:estado, t.estado) " +
                    "AND t.matricula = COALESCE(:matricula, t.matricula) " +
                    "AND t.horaEntrada >= COALESCE(:desde, t.horaEntrada) " +
                    "AND t.horaEntrada <= COALESCE(:hasta, t.horaEntrada) " +
                    "AND (:idUsuario IS NULL OR EXISTS (" +
                    "SELECT 1 FROM Usuarios u JOIN u.abonados a " +
                    "WHERE u.id = :idUsuario AND a = t.abonado))",
            countQuery = "SELECT COUNT(t) " +
                    "FROM Tickets t " +
                    "WHERE t.estado = COALESCE(:estado, t.estado) " +
                    "AND t.matricula = COALESCE(:matricula, t.matricula) " +
                    "AND t.horaEntrada >= COALESCE(:desde, t.horaEntrada) " +
                    "AND t.horaEntrada <= COALESCE(:hasta, t.horaEntrada) " +
                    "AND (:idUsuario IS NULL OR EXISTS (" +
                    "SELECT 1 FROM Usuarios u JOIN u.abonados a " +
                    "WHERE u.id = :idUsuario AND a = t.abonado))"
    )
    Page<listadoTickets> listarTickets(
            @Param("estado") String estado,
            @Param("matricula") String matricula,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            @Param("idUsuario") Integer idUsuario,
            Pageable pageable
    );
    //Lista de tickets

    @Query(
            "SELECT new es.safareyes.parkingapp.dtos.detalleTicketBase(" +
                    "t.id, t.matricula, t.horaEntrada, t.horaSalida, t.estado, t.minutos, " +
                    "p.numero, p.planta, " +
                    "tr.minCortesia, tr.precioPorMin, " +
                    "t.descuento, t.importeDescuento, t.importe) " +
                    "FROM Tickets t " +
                    "JOIN t.plaza p " +
                    "JOIN t.tarifa tr " +
                    "WHERE t.id = :id " +
                    "AND (:idUsuario IS NULL OR EXISTS (" +
                    "SELECT 1 FROM Usuarios u JOIN u.abonados a " +
                    "WHERE u.id = :idUsuario AND a = t.abonado))"
    )
    Optional<detalleTicketBase> detalleTicketBase(
            @Param("id") Integer id,
            @Param("idUsuario") Integer idUsuario);
    //Detalle de ticket


    @Query(
            nativeQuery = true,
            value = "SELECT CAST(t.hora_salida AS DATE) AS dia, " +
                    "COUNT(*) AS num_tickets, " +
                    "SUM(t.importe) AS recaudacion " +
                    "FROM parkingapp.tickets t " +
                    "WHERE t.estado = 'PAGADO' " +
                    "AND t.hora_salida IS NOT NULL " +
                    "AND (CAST(:desde AS TIMESTAMP) IS NULL OR t.hora_salida >= CAST(:desde AS TIMESTAMP)) " +
                    "AND (CAST(:hasta AS TIMESTAMP) IS NULL OR t.hora_salida <= CAST(:hasta AS TIMESTAMP)) " +
                    "GROUP BY CAST(t.hora_salida AS DATE) " +
                    "ORDER BY dia"
    )
    List<recaudacionDia> recaudacionPorDia(
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta);
    //Recaudacion por dia


    //Esto es por ver los ticket activos y uno de los post
    boolean existsByMatriculaAndEstado(String matricula, String estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Tickets t WHERE t.id = :id")
    Optional<Tickets> buscarPorIdBloqueado(@Param("id") Integer id);
    //Buscar ID

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Tickets t WHERE t.matricula = :matricula AND t.estado = 'ACTIVO'")
    Optional<Tickets> buscarTicketActivoBloqueado(
            @Param("matricula") String matricula
    );

}

-- Ejecuta estas consultas en DBeaver, seleccionando el esquema parkingapp.
-- Sirven para comprobar por qué la matrícula 3241RFD ha pagado 0,00 €.

-- 1) Comprueba si hay abonos registrados para esa matrícula y sus fechas.
SELECT id, matricula, fecha_ini, fecha_fin,
       (CURRENT_DATE BETWEEN fecha_ini AND fecha_fin) AS abono_vigente_hoy
FROM parkingapp.abonado
WHERE UPPER(matricula) = '3241RFD'
ORDER BY fecha_ini DESC;

-- 2) Comprueba si el ticket quedó asociado a un abono al registrar la entrada.
SELECT t.id AS ticket, t.matricula, t.estado, t.hora_entrada, t.hora_salida,
       t.minutos, t.importe, t.id_abonado,
       a.fecha_ini, a.fecha_fin,
       (a.id IS NOT NULL AND CURRENT_DATE BETWEEN a.fecha_ini AND a.fecha_fin) AS abono_vigente_hoy
FROM parkingapp.tickets t
LEFT JOIN parkingapp.abonado a ON a.id = t.id_abonado
WHERE UPPER(t.matricula) = '3241RFD'
ORDER BY t.id DESC;

-- Regla actual de ParkControl: si el ticket está asociado a un abono vigente
-- en la fecha de salida, el importe del ticket es 0,00 €.

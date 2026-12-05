package cl.checkpoint.reservas.repository;

import cl.checkpoint.reservas.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /** Reservas vigentes (no canceladas) en un bloque horario. */
    List<Reserva> findByFechaAndHorarioAndEstadoNot(String fecha, String horario, String estado);
}

package cl.checkpoint.reservas.service;

import cl.checkpoint.reservas.model.Reserva;
import cl.checkpoint.reservas.repository.ReservaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ReservaService {
    static final String ACTIVA = "ACTIVA";
    static final String CANCELADA = "CANCELADA";

    private final ReservaRepository repo;

    public ReservaService(ReservaRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Reserva> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Reserva obtener(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva " + id + " no encontrada"));
    }

    public Reserva crear(Reserva item) {
        validarEspacioLibre(item, null);
        item.setEstado(ACTIVA);
        return repo.save(item);
    }

    /** PUT: reemplaza los datos de la reserva; el estado solo cambia con /cancelar. */
    public Reserva actualizar(Long id, Reserva item) {
        Reserva actual = obtener(id);
        validarEspacioLibre(item, id);
        actual.setClienteId(item.getClienteId());
        actual.setEspacio(item.getEspacio());
        actual.setFecha(item.getFecha());
        actual.setHorario(item.getHorario());
        return repo.save(actual);
    }

    public void eliminar(Long id) {
        repo.delete(obtener(id));
    }

    @Transactional(readOnly = true)
    public List<Reserva> ocupadas(String fecha, String horario) {
        return repo.findByFechaAndHorarioAndEstadoNot(fecha, horario, CANCELADA);
    }

    public Reserva cancelar(Long id) {
        Reserva r = obtener(id);
        r.setEstado(CANCELADA);
        return repo.save(r);
    }

    /** Regla de negocio: un espacio no puede tener dos reservas vigentes en el mismo bloque. */
    private void validarEspacioLibre(Reserva item, Long idActual) {
        boolean ocupado = ocupadas(item.getFecha(), item.getHorario()).stream()
                .anyMatch(r -> item.getEspacio().equalsIgnoreCase(r.getEspacio()) && !r.getId().equals(idActual));
        if (ocupado) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Espacio ocupado en ese horario");
        }
    }
}

package cl.contacto.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.contacto.model.MensajeHilo;

public interface MensajeHiloRepository extends JpaRepository<MensajeHilo, Long> {

    List<MensajeHilo> findByContactoIdOrderByFechaEnvioAscIdAsc(Long contactoId);

    void deleteByContactoId(Long contactoId);
}

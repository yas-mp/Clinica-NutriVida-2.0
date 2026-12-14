package cl.contacto.service;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.contacto.dto.ContactoRequestDTO;
import cl.contacto.dto.ContactoRespuestaRequestDTO;
import cl.contacto.dto.ContactoResponseDTO;
import cl.contacto.dto.MensajeHiloRequestDTO;
import cl.contacto.dto.MensajeHiloResponseDTO;
import cl.contacto.model.Contacto;
import cl.contacto.model.MensajeHilo;
import cl.contacto.repository.ContactoRepository;
import cl.contacto.repository.MensajeHiloRepository;

@Service
public class ContactoService {

    private static final Logger logger = LoggerFactory.getLogger(ContactoService.class);

    private static final String ESTADO_PENDIENTE = "Pendiente";
    private static final String ESTADO_LEIDO = "Leído";
    private static final String ESTADO_RESPONDIDO = "Respondido";
    private static final String ASUNTO_POR_DEFECTO = "Consulta general";

    private static final String ROL_USUARIO = "USUARIO";
    private static final String ROL_PACIENTE = "PACIENTE";
    private static final String ROL_NUTRICIONISTA = "NUTRICIONISTA";
    private static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";
    private static final String NOMBRE_ADMINISTRADOR = "Administrador NutriVida";

    private static final Set<String> ROLES_PERMITIDOS = Set.of(
            ROL_USUARIO,
            ROL_PACIENTE,
            ROL_NUTRICIONISTA,
            ROL_ADMINISTRADOR);

    private final ContactoRepository contactoRepository;
    private final MensajeHiloRepository mensajeHiloRepository;

    public ContactoService(
            ContactoRepository contactoRepository,
            MensajeHiloRepository mensajeHiloRepository) {
        this.contactoRepository = contactoRepository;
        this.mensajeHiloRepository = mensajeHiloRepository;
    }

    private ContactoResponseDTO mapToDTO(Contacto contacto) {
        return new ContactoResponseDTO(
            contacto.getId(),
            contacto.getNombre(),
            contacto.getCorreo(),
            contacto.getTelefono(),
            contacto.getAsunto(),
            contacto.getMensaje(),
            contacto.getLeido(),
            contacto.getEstado(),
            contacto.getRespuesta(),
            contacto.getFechaEnvio(),
            contacto.getFechaRespuesta(),
            obtenerHilo(contacto.getId())
        );
    }

    private MensajeHiloResponseDTO mapToDTO(MensajeHilo mensaje) {
        return new MensajeHiloResponseDTO(
            mensaje.getId(),
            mensaje.getContactoId(),
            mensaje.getEmisorRol(),
            mensaje.getEmisorNombre(),
            mensaje.getContenido(),
            mensaje.getLeido(),
            mensaje.getFechaEnvio()
        );
    }

    private List<MensajeHiloResponseDTO> obtenerHilo(Long contactoId) {
        return mensajeHiloRepository.findByContactoIdOrderByFechaEnvioAscIdAsc(contactoId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private Contacto mapToEntidad(ContactoRequestDTO dto) {
        Contacto contacto = new Contacto();
        String telefono = textoOpcional(dto.getTelefono());
        String asunto = textoOpcional(dto.getAsunto());

        contacto.setNombre(dto.getNombre().trim());
        contacto.setCorreo(dto.getCorreo().trim().toLowerCase(Locale.ROOT));
        contacto.setTelefono(telefono);
        contacto.setAsunto(asunto != null ? asunto : ASUNTO_POR_DEFECTO);
        contacto.setMensaje(dto.getMensaje().trim());
        contacto.setLeido(false);
        contacto.setEstado(ESTADO_PENDIENTE);
        return contacto;
    }

    private String textoOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private String normalizarEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new RuntimeException(
                "El estado es obligatorio. Valores permitidos: Pendiente, Leído, Respondido");
        }

        String sinAcentos = Normalizer.normalize(estado.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);

        return switch (sinAcentos) {
            case "pendiente" -> ESTADO_PENDIENTE;
            case "leido" -> ESTADO_LEIDO;
            case "respondido" -> ESTADO_RESPONDIDO;
            default -> throw new RuntimeException(
                "Estado no válido: " + estado
                    + ". Valores permitidos: Pendiente, Leído, Respondido");
        };
    }

    private String normalizarEmisorRol(String emisorRol, String rolPorDefecto) {
        if (emisorRol == null || emisorRol.isBlank()) {
            if (rolPorDefecto == null) {
                throw new RuntimeException(
                    "El rol del emisor es obligatorio. Valores permitidos: "
                        + "USUARIO, PACIENTE, NUTRICIONISTA, ADMINISTRADOR");
            }
            return rolPorDefecto;
        }

        String rol = Normalizer.normalize(emisorRol.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT);

        if ("ADMIN".equals(rol)) {
            rol = ROL_ADMINISTRADOR;
        }

        if (!ROLES_PERMITIDOS.contains(rol)) {
            throw new RuntimeException(
                "Rol de emisor no válido: " + emisorRol
                    + ". Valores permitidos: USUARIO, PACIENTE, NUTRICIONISTA, ADMINISTRADOR");
        }
        return rol;
    }

    private MensajeHilo guardarMensajeHilo(
            Long contactoId,
            String emisorRol,
            String emisorNombre,
            String contenido,
            boolean leido,
            LocalDateTime fechaEnvio) {
        MensajeHilo mensaje = new MensajeHilo();
        mensaje.setContactoId(contactoId);
        mensaje.setEmisorRol(emisorRol);
        mensaje.setEmisorNombre(emisorNombre);
        mensaje.setContenido(contenido);
        mensaje.setLeido(leido);
        mensaje.setFechaEnvio(fechaEnvio != null ? fechaEnvio : LocalDateTime.now());
        return mensajeHiloRepository.save(mensaje);
    }

    private void marcarHiloComoLeido(Long contactoId) {
        List<MensajeHilo> hilo = mensajeHiloRepository
                .findByContactoIdOrderByFechaEnvioAscIdAsc(contactoId);
        hilo.forEach(mensaje -> mensaje.setLeido(true));
        mensajeHiloRepository.saveAll(hilo);
    }

    private Contacto obtenerContacto(Long id) {
        return contactoRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new RuntimeException("Mensaje de contacto no encontrado con ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<ContactoResponseDTO> listarMensajes() {
        logger.info("Consultando lista completa de mensajes de contacto...");
        List<Contacto> mensajes = contactoRepository.findAllByOrderByFechaEnvioDesc();
        logger.debug("FindAll() retornó {} mensajes de contacto", mensajes.size());
        return mensajes.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<ContactoResponseDTO> buscarPorId(Long id) {
        logger.info("Consultando mensaje de contacto por ID: {}", id);
        Contacto contacto = obtenerContacto(id);
        return Optional.of(mapToDTO(contacto));
    }

    @Transactional(readOnly = true)
    public List<ContactoResponseDTO> listarPorEstado(String estado) {
        String estadoNormalizado = normalizarEstado(estado);
        logger.info("Consultando mensajes de contacto con estado: {}", estadoNormalizado);
        return contactoRepository.findByEstadoIgnoreCaseOrderByFechaEnvioDesc(estadoNormalizado)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ContactoResponseDTO> listarNoLeidos() {
        logger.info("Consultando mensajes de contacto no leídos...");
        return contactoRepository.findByLeidoFalseOrderByFechaEnvioDesc()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ContactoResponseDTO> listarPorCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new RuntimeException(
                "El correo es obligatorio para consultar los mensajes del usuario");
        }

        String correoNormalizado = correo.trim().toLowerCase(Locale.ROOT);
        logger.info("Consultando mensajes de contacto del correo: {}", correoNormalizado);

        return contactoRepository.findByCorreoIgnoreCaseOrderByFechaEnvioDesc(correoNormalizado)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ContactoResponseDTO crearMensaje(ContactoRequestDTO dto) {
        logger.info("Registrando nuevo mensaje de contacto de: {}", dto.getCorreo());
        Contacto nuevoMensaje = mapToEntidad(dto);
        Contacto guardado = contactoRepository.save(nuevoMensaje);

        String rolEmisor = normalizarEmisorRol(dto.getEmisorRol(), ROL_USUARIO);
        guardarMensajeHilo(
                guardado.getId(),
                rolEmisor,
                guardado.getNombre(),
                guardado.getMensaje(),
                false,
                guardado.getFechaEnvio());

        logger.info("Mensaje de contacto creado exitosamente con ID: {}", guardado.getId());
        return mapToDTO(guardado);
    }

    @Transactional
    public ContactoResponseDTO marcarLeido(Long id, Boolean leido) {
        logger.info("Actualizando estado de lectura del mensaje ID {} a leido={}", id, leido);
        Contacto contacto = obtenerContacto(id);

        boolean estaLeido = Boolean.TRUE.equals(leido);
        contacto.setLeido(estaLeido);

        if (estaLeido && ESTADO_PENDIENTE.equals(contacto.getEstado())) {
            contacto.setEstado(ESTADO_LEIDO);
        } else if (!estaLeido && !ESTADO_RESPONDIDO.equals(contacto.getEstado())) {
            contacto.setEstado(ESTADO_PENDIENTE);
        }

        return mapToDTO(contactoRepository.save(contacto));
    }

    @Transactional
    public ContactoResponseDTO cambiarEstado(Long id, String estado) {
        String estadoNormalizado = normalizarEstado(estado);
        logger.info("Cambiando estado del mensaje ID {} a {}", id, estadoNormalizado);

        Contacto contacto = obtenerContacto(id);

        contacto.setEstado(estadoNormalizado);
        contacto.setLeido(!ESTADO_PENDIENTE.equals(estadoNormalizado));

        return mapToDTO(contactoRepository.save(contacto));
    }

    @Transactional
    public ContactoResponseDTO responderMensaje(Long id, ContactoRespuestaRequestDTO dto) {
        logger.info("Registrando respuesta del administrador para el mensaje de contacto ID: {}", id);

        Contacto contacto = obtenerContacto(id);
        String respuesta = dto.getRespuesta().trim();
        LocalDateTime ahora = LocalDateTime.now();

        contacto.setRespuesta(respuesta);
        contacto.setEstado(ESTADO_RESPONDIDO);
        contacto.setLeido(true);
        contacto.setFechaRespuesta(ahora);
        Contacto actualizado = contactoRepository.save(contacto);

        guardarMensajeHilo(
                actualizado.getId(),
                ROL_ADMINISTRADOR,
                NOMBRE_ADMINISTRADOR,
                respuesta,
                true,
                ahora);
        marcarHiloComoLeido(actualizado.getId());

        logger.info("Mensaje ID {} respondido correctamente", actualizado.getId());
        return mapToDTO(actualizado);
    }

    @Transactional
    public ContactoResponseDTO agregarMensajeHilo(Long id, MensajeHiloRequestDTO dto) {
        logger.info("Agregando nueva réplica al hilo del mensaje de contacto ID: {}", id);

        Contacto contacto = obtenerContacto(id);

        String rolEmisor = normalizarEmisorRol(dto.getEmisorRol(), ROL_USUARIO);
        String nombreEmisor = dto.getEmisorNombre().trim();
        String contenido = dto.getContenido().trim();
        LocalDateTime ahora = LocalDateTime.now();

        if (ROL_ADMINISTRADOR.equals(rolEmisor)) {
            contacto.setRespuesta(contenido);
            contacto.setFechaRespuesta(ahora);
            contacto.setLeido(true);
            contacto.setEstado(ESTADO_RESPONDIDO);

            Contacto actualizado = contactoRepository.save(contacto);
            guardarMensajeHilo(
                    actualizado.getId(),
                    ROL_ADMINISTRADOR,
                    nombreEmisor,
                    contenido,
                    true,
                    ahora);
            marcarHiloComoLeido(actualizado.getId());
            return mapToDTO(actualizado);
        }

        // Réplica de un usuario (paciente o nutricionista): vuelve a quedar
        // pendiente de atención para el administrador.
        contacto.setLeido(false);
        contacto.setEstado(ESTADO_PENDIENTE);

        Contacto actualizado = contactoRepository.save(contacto);
        guardarMensajeHilo(
                actualizado.getId(),
                rolEmisor,
                nombreEmisor,
                contenido,
                false,
                ahora);

        logger.info("Réplica {} agregada al hilo del contacto ID {}", rolEmisor, actualizado.getId());
        return mapToDTO(actualizado);
    }

    @Transactional
    public void eliminarMensaje(Long id) {
        logger.info("Eliminando mensaje de contacto con ID: {}", id);
        Contacto contacto = obtenerContacto(id);
        mensajeHiloRepository.deleteByContactoId(contacto.getId());
        contactoRepository.delete(contacto);
        logger.info("Mensaje de contacto ID {} eliminado correctamente", id);
    }
}

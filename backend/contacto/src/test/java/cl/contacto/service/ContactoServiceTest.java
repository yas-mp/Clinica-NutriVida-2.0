package cl.contacto.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.contacto.dto.ContactoRequestDTO;
import cl.contacto.dto.ContactoResponseDTO;
import cl.contacto.dto.ContactoRespuestaRequestDTO;
import cl.contacto.model.Contacto;
import cl.contacto.repository.ContactoRepository;

@ExtendWith(MockitoExtension.class)
class ContactoServiceTest {

    @Mock
    private ContactoRepository contactoRepository;

    @InjectMocks
    private ContactoService contactoService;

    private Contacto contactoBase;

    @BeforeEach
    void setUp() {
        contactoBase = new Contacto();
        contactoBase.setId(1L);
        contactoBase.setNombre("Juan Pérez");
        contactoBase.setCorreo("juan@nutrivida.cl");
        contactoBase.setTelefono("+56912345678");
        contactoBase.setAsunto("Consulta nutricional");
        contactoBase.setMensaje("Quisiera agendar evaluación.");
        contactoBase.setLeido(false);
        contactoBase.setEstado("Pendiente");
        contactoBase.setFechaEnvio(LocalDateTime.now());
    }

    @Test
    void listarMensajes_debeRetornarListaDTO() {
        when(contactoRepository.findAllByOrderByFechaEnvioDesc()).thenReturn(List.of(contactoBase));

        List<ContactoResponseDTO> resultado = contactoService.listarMensajes();

        assertEquals(1, resultado.size());
        assertEquals("Juan Pérez", resultado.get(0).getNombre());
        verify(contactoRepository).findAllByOrderByFechaEnvioDesc();
    }

    @Test
    void buscarPorId_cuandoExiste_debeRetornarDTO() {
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contactoBase));

        Optional<ContactoResponseDTO> resultado = contactoService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("juan@nutrivida.cl", resultado.get().getCorreo());
    }

    @Test
    void buscarPorId_cuandoNoExiste_debeLanzarExcepcion() {
        when(contactoRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> contactoService.buscarPorId(99L));
        assertTrue(ex.getMessage().contains("99"));
    }

    @Test
    void listarPorEstado_conAcentoYSinAcento_debeNormalizarYListar() {
        when(contactoRepository.findByEstadoIgnoreCaseOrderByFechaEnvioDesc("Leído"))
                .thenReturn(List.of(contactoBase));

        List<ContactoResponseDTO> resultado = contactoService.listarPorEstado("  leido ");

        assertEquals(1, resultado.size());
        verify(contactoRepository).findByEstadoIgnoreCaseOrderByFechaEnvioDesc("Leído");
    }

    @Test
    void listarPorEstado_cuandoEsNuloOBlanco_debeLanzarExcepcion() {
        assertThrows(RuntimeException.class, () -> contactoService.listarPorEstado(null));
        assertThrows(RuntimeException.class, () -> contactoService.listarPorEstado("   "));
    }

    @Test
    void listarPorEstado_cuandoEsInvalido_debeLanzarExcepcion() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> contactoService.listarPorEstado("Archivado"));
        assertTrue(ex.getMessage().contains("Estado no válido"));
    }

    @Test
    void listarNoLeidos_debeRetornarNoLeidos() {
        when(contactoRepository.findByLeidoFalseOrderByFechaEnvioDesc()).thenReturn(List.of(contactoBase));

        List<ContactoResponseDTO> resultado = contactoService.listarNoLeidos();

        assertEquals(1, resultado.size());
        assertFalse(resultado.get(0).getLeido());
    }

    @Test
    void crearMensaje_conCamposOpcionales_debeGuardarConTrimYMinusculas() {
        ContactoRequestDTO dto = new ContactoRequestDTO();
        dto.setNombre("  María López  ");
        dto.setCorreo("  MARIA@GMAIL.COM ");
        dto.setTelefono(" +56987654321 ");
        dto.setAsunto("  Plan deportivo  ");
        dto.setMensaje("  Consulta por plan  ");

        when(contactoRepository.save(any(Contacto.class))).thenAnswer(inv -> {
            Contacto c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        ContactoResponseDTO creado = contactoService.crearMensaje(dto);

        assertEquals(10L, creado.getId());
        assertEquals("María López", creado.getNombre());
        assertEquals("maria@gmail.com", creado.getCorreo());
        assertEquals("+56987654321", creado.getTelefono());
        assertEquals("Plan deportivo", creado.getAsunto());
        assertEquals("Pendiente", creado.getEstado());
        assertFalse(creado.getLeido());
    }

    @Test
    void crearMensaje_sinTelefonoNiAsunto_debeAsignarValoresPorDefecto() {
        ContactoRequestDTO dto = new ContactoRequestDTO();
        dto.setNombre("Carlos Ruiz");
        dto.setCorreo("carlos@gmail.com");
        dto.setTelefono("   ");
        dto.setAsunto(null);
        dto.setMensaje("Hola");

        when(contactoRepository.save(any(Contacto.class))).thenAnswer(inv -> inv.getArgument(0));

        ContactoResponseDTO creado = contactoService.crearMensaje(dto);

        assertNull(creado.getTelefono());
        assertEquals("Consulta general", creado.getAsunto());
    }

    @Test
    void marcarLeido_dePendienteALeido_debeActualizarEstado() {
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contactoBase));
        when(contactoRepository.save(any(Contacto.class))).thenAnswer(inv -> inv.getArgument(0));

        ContactoResponseDTO resultado = contactoService.marcarLeido(1L, true);

        assertTrue(resultado.getLeido());
        assertEquals("Leído", resultado.getEstado());
    }

    @Test
    void marcarLeido_deLeidoANoLeido_debeVolverAPendiente() {
        contactoBase.setLeido(true);
        contactoBase.setEstado("Leído");
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contactoBase));
        when(contactoRepository.save(any(Contacto.class))).thenAnswer(inv -> inv.getArgument(0));

        ContactoResponseDTO resultado = contactoService.marcarLeido(1L, false);

        assertFalse(resultado.getLeido());
        assertEquals("Pendiente", resultado.getEstado());
    }

    @Test
    void marcarLeido_cuandoYaEstaRespondidoYSeMarcaNoLeido_mantieneEstadoRespondido() {
        contactoBase.setLeido(true);
        contactoBase.setEstado("Respondido");
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contactoBase));
        when(contactoRepository.save(any(Contacto.class))).thenAnswer(inv -> inv.getArgument(0));

        ContactoResponseDTO resultado = contactoService.marcarLeido(1L, false);

        assertFalse(resultado.getLeido());
        assertEquals("Respondido", resultado.getEstado());
    }

    @Test
    void cambiarEstado_aPendiente_debeMarcarLeidoFalse() {
        contactoBase.setLeido(true);
        contactoBase.setEstado("Leído");
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contactoBase));
        when(contactoRepository.save(any(Contacto.class))).thenAnswer(inv -> inv.getArgument(0));

        ContactoResponseDTO resultado = contactoService.cambiarEstado(1L, "pendiente");

        assertEquals("Pendiente", resultado.getEstado());
        assertFalse(resultado.getLeido());
    }

    @Test
    void responderMensaje_debeGuardarRespuestaYMarcarRespondido() {
        ContactoRespuestaRequestDTO respuestaDTO = new ContactoRespuestaRequestDTO();
        respuestaDTO.setRespuesta("  Hola Juan, tenemos horas disponibles mañana. ");

        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contactoBase));
        when(contactoRepository.save(any(Contacto.class))).thenAnswer(inv -> inv.getArgument(0));

        ContactoResponseDTO resultado = contactoService.responderMensaje(1L, respuestaDTO);

        assertEquals("Hola Juan, tenemos horas disponibles mañana.", resultado.getRespuesta());
        assertEquals("Respondido", resultado.getEstado());
        assertTrue(resultado.getLeido());
        assertNotNull(resultado.getFechaRespuesta());
    }

    @Test
    void eliminarMensaje_cuandoExiste_debeEliminar() {
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contactoBase));

        contactoService.eliminarMensaje(1L);

        verify(contactoRepository).delete(contactoBase);
    }

    @Test
    void eliminarMensaje_cuandoNoExiste_debeLanzarExcepcion() {
        when(contactoRepository.findById(50L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> contactoService.eliminarMensaje(50L));
        verify(contactoRepository, never()).delete(any());
    }
}
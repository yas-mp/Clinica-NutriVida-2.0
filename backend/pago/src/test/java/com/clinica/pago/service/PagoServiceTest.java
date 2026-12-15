package com.clinica.pago.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.pago.client.UsuarioClient;
import com.clinica.pago.dto.PagoRequestDTO;
import com.clinica.pago.dto.PagoResponseDTO;
import com.clinica.pago.model.Pago;
import com.clinica.pago.repository.PagoRepository;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private UsuarioClient usuarioClient;

    @InjectMocks
    private PagoService pagoService;

    private Pago pagoBase;

    @BeforeEach
    void setUp() {
        pagoBase = new Pago();
        pagoBase.setId(1L);
        pagoBase.setNumeroComprobante("PAY-123456");
        pagoBase.setUsuarioId(10L);
        pagoBase.setRutPaciente("188663338");
        pagoBase.setTitular("Juan Pérez");
        pagoBase.setCorreo("juan@nutrivida.cl");
        pagoBase.setIdReserva("RES-001");
        pagoBase.setIdServicio(2L);
        pagoBase.setCodigoServicio("NUT-DEP");
        pagoBase.setServicioNombre("Nutrición Deportiva");
        pagoBase.setMetodoPago("Debito");
        pagoBase.setUltimos4Digitos("4321");
        pagoBase.setMonto(35000);
        pagoBase.setEstado("Aprobado");
        pagoBase.setObservacion("Pago ok");
        pagoBase.setFechaPago(LocalDate.of(2026, 11, 23));
        pagoBase.setFechaCreacion(LocalDateTime.now());
    }

    @Test
    void listarPagos_debeRetornarListaDTO() {
        when(pagoRepository.findAllByOrderByFechaCreacionDesc()).thenReturn(List.of(pagoBase));

        List<PagoResponseDTO> resultado = pagoService.listarPagos();

        assertEquals(1, resultado.size());
        assertEquals("PAY-123456", resultado.get(0).getNumeroComprobante());
    }

    @Test
    void buscarPorId_cuandoExiste_debeRetornarDTO() {
        when(pagoRepository.findById(1L)).thenReturn(Optional.of(pagoBase));

        Optional<PagoResponseDTO> resultado = pagoService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(35000, resultado.get().getMonto());
    }

    @Test
    void buscarPorId_cuandoNoExiste_debeLanzarExcepcion() {
        when(pagoRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> pagoService.buscarPorId(99L));
        assertTrue(ex.getMessage().contains("99"));
    }

    @Test
    void buscarPorComprobante_cuandoExiste_debeNormalizarYRetornar() {
        when(pagoRepository.findByNumeroComprobante("PAY-123456")).thenReturn(Optional.of(pagoBase));

        Optional<PagoResponseDTO> resultado = pagoService.buscarPorComprobante("  pay-123456 ");

        assertTrue(resultado.isPresent());
        assertEquals("PAY-123456", resultado.get().getNumeroComprobante());
    }

    @Test
    void buscarPorComprobante_cuandoEsNuloONoExiste_debeLanzarExcepcion() {
        when(pagoRepository.findByNumeroComprobante(null)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> pagoService.buscarPorComprobante(null));
    }

    @Test
    void listarPorUsuario_debeRetornarPagos() {
        when(pagoRepository.findByUsuarioIdOrderByFechaCreacionDesc(10L)).thenReturn(List.of(pagoBase));

        List<PagoResponseDTO> resultado = pagoService.listarPorUsuario(10L);

        assertEquals(1, resultado.size());
        assertEquals(10L, resultado.get(0).getUsuarioId());
    }

    @Test
    void listarPorRut_debeLimpiarRutYListar() {
        when(pagoRepository.findByRutPacienteOrderByFechaCreacionDesc("188663338"))
                .thenReturn(List.of(pagoBase));

        List<PagoResponseDTO> resultado = pagoService.listarPorRut("18.866.333-8");

        assertEquals(1, resultado.size());
        verify(pagoRepository).findByRutPacienteOrderByFechaCreacionDesc("188663338");
    }

    @Test
    void listarPorRut_cuandoRutEsNuloOInvalido_debeLanzarExcepcion() {
        assertThrows(RuntimeException.class, () -> pagoService.listarPorRut(null));
        assertThrows(RuntimeException.class, () -> pagoService.listarPorRut("123"));
    }

    @Test
    void listarPorEstado_conAcentosYValoresValidos_debeNormalizar() {
        when(pagoRepository.findByEstadoIgnoreCaseOrderByFechaCreacionDesc("Aprobado"))
                .thenReturn(List.of(pagoBase));

        List<PagoResponseDTO> resultado = pagoService.listarPorEstado("  aprobado ");

        assertEquals(1, resultado.size());
    }

    @Test
    void listarPorEstado_cuandoEsInvalido_debeLanzarExcepcion() {
        assertThrows(RuntimeException.class, () -> pagoService.listarPorEstado("Expirado"));
    }

    @Test
    void registrarPago_conComprobanteAutomaticoYValoresPorDefecto_debeGuardar() {
        PagoRequestDTO dto = new PagoRequestDTO();
        dto.setUsuarioId(10L);
        dto.setRutPaciente("12.345.678-k");
        dto.setTitular("  Ana Gómez  ");
        dto.setCorreo("  ANA@GMAIL.COM ");
        dto.setIdServicio(1L);
        dto.setCodigoServicio("nut-gen");
        dto.setServicioNombre("Consulta General");
        dto.setMetodoPago("  débito ");
        dto.setUltimos4Digitos(" 9876 ");
        dto.setMonto(25000);
        dto.setEstado(null);
        dto.setObservacion("   ");
        dto.setFechaPago(null);

        doNothing().when(usuarioClient).validarExistencia(10L);
        when(pagoRepository.existsByNumeroComprobante(anyString())).thenReturn(false);
        when(pagoRepository.save(any(Pago.class))).thenAnswer(inv -> {
            Pago p = inv.getArgument(0);
            p.setId(5L);
            return p;
        });

        PagoResponseDTO creado = pagoService.registrarPago(dto);

        assertEquals(5L, creado.getId());
        assertEquals("12345678K", creado.getRutPaciente());
        assertEquals("ana@gmail.com", creado.getCorreo());
        assertEquals("NUT-GEN", creado.getCodigoServicio());
        assertEquals("Debito", creado.getMetodoPago());
        assertEquals("Aprobado", creado.getEstado());
        assertEquals("Pago registrado en el portal de simulación", creado.getObservacion());
        assertEquals(LocalDate.now(), creado.getFechaPago());
        assertTrue(creado.getNumeroComprobante().startsWith("PAY-"));
    }

    @Test
    void registrarPago_conComprobantePersonalizadoYFallbackUUID_debeGuardar() {
        PagoRequestDTO dto = new PagoRequestDTO();
        dto.setUsuarioId(10L);
        dto.setRutPaciente("188663338");
        dto.setTitular("Juan Pérez");
        dto.setCorreo("juan@nutrivida.cl");
        dto.setIdReserva("RES-99");
        dto.setIdServicio(2L);
        dto.setCodigoServicio("NUT-DEP");
        dto.setServicioNombre("Deportiva");
        dto.setMetodoPago("crédito");
        dto.setUltimos4Digitos("1111");
        dto.setMonto(40000);
        dto.setEstado("Pendiente");
        dto.setObservacion("Observación manual");
        dto.setFechaPago(LocalDate.of(2026, 11, 20));
        dto.setNumeroComprobante("pay-custom-01");

        when(pagoRepository.existsByNumeroComprobante("PAY-CUSTOM-01")).thenReturn(false);
        when(pagoRepository.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));

        PagoResponseDTO creado = pagoService.registrarPago(dto);

        assertEquals("PAY-CUSTOM-01", creado.getNumeroComprobante());
        assertEquals("Credito", creado.getMetodoPago());
        assertEquals("Pendiente", creado.getEstado());
        assertEquals("Observación manual", creado.getObservacion());
    }

    @Test
    void registrarPago_cuandoComprobanteYaExiste_debeLanzarExcepcion() {
        PagoRequestDTO dto = new PagoRequestDTO();
        dto.setUsuarioId(10L);
        dto.setRutPaciente("188663338");
        dto.setTitular("Juan");
        dto.setCorreo("juan@test.cl");
        dto.setCodigoServicio("NUT");
        dto.setServicioNombre("Consulta");
        dto.setMetodoPago("prepago");
        dto.setUltimos4Digitos("2222");
        dto.setMonto(20000);
        dto.setNumeroComprobante("PAY-123456");

        when(pagoRepository.existsByNumeroComprobante("PAY-123456")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> pagoService.registrarPago(dto));
        assertTrue(ex.getMessage().contains("Ya existe un pago"));
    }

    @Test
    void registrarPago_cuandoColisionan10IntentosDeComprobante_usaUUID() {
        PagoRequestDTO dto = new PagoRequestDTO();
        dto.setUsuarioId(10L);
        dto.setRutPaciente("188663338");
        dto.setTitular("Juan");
        dto.setCorreo("juan@test.cl");
        dto.setCodigoServicio("NUT");
        dto.setServicioNombre("Consulta");
        dto.setMetodoPago("Prepago");
        dto.setUltimos4Digitos("2222");
        dto.setMonto(20000);

        when(pagoRepository.existsByNumeroComprobante(anyString())).thenReturn(true);
        when(pagoRepository.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));

        PagoResponseDTO creado = pagoService.registrarPago(dto);

        assertTrue(creado.getNumeroComprobante().startsWith("PAY-"));
        assertEquals(16, creado.getNumeroComprobante().length()); // "PAY-" + 12 chars UUID
    }

    @Test
    void registrarPago_cuandoMetodoPagoEsNuloOInvalido_debeLanzarExcepcion() {
        PagoRequestDTO dto = new PagoRequestDTO();
        dto.setRutPaciente("188663338");
        dto.setTitular("Juan");
        dto.setCorreo("juan@test.cl");
        dto.setCodigoServicio("NUT");
        dto.setServicioNombre("Consulta");
        dto.setMetodoPago(null);

        assertThrows(RuntimeException.class, () -> pagoService.registrarPago(dto));

        dto.setMetodoPago("Efectivo");
        assertThrows(RuntimeException.class, () -> pagoService.registrarPago(dto));
    }

    @Test
    void cambiarEstado_deAprobadoARechazado_debeActualizar() {
        when(pagoRepository.findById(1L)).thenReturn(Optional.of(pagoBase));
        when(pagoRepository.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));

        PagoResponseDTO actualizado = pagoService.cambiarEstado(1L, "Rechazado");

        assertEquals("Rechazado", actualizado.getEstado());
    }

    @Test
    void cambiarEstado_cuandoPagoEstaAnulado_debeLanzarExcepcion() {
        pagoBase.setEstado("Anulado");
        when(pagoRepository.findById(1L)).thenReturn(Optional.of(pagoBase));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> pagoService.cambiarEstado(1L, "Aprobado"));
        assertTrue(ex.getMessage().contains("anulado"));
    }

    @Test
    void anularPago_cuandoEstaAprobado_debeAnularYActualizarObservacion() {
        when(pagoRepository.findById(1L)).thenReturn(Optional.of(pagoBase));
        when(pagoRepository.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));

        PagoResponseDTO anulado = pagoService.anularPago(1L);

        assertEquals("Anulado", anulado.getEstado());
        assertEquals("Pago anulado desde el portal de administración", anulado.getObservacion());
    }

    @Test
    void anularPago_cuandoYaEstaAnulado_debeLanzarExcepcion() {
        pagoBase.setEstado("Anulado");
        when(pagoRepository.findById(1L)).thenReturn(Optional.of(pagoBase));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> pagoService.anularPago(1L));
        assertTrue(ex.getMessage().contains("ya se encuentra anulado"));
    }
}
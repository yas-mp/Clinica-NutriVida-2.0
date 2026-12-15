package com.clinica.pago.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.clinica.pago.dto.PagoRequestDTO;
import com.clinica.pago.dto.PagoResponseDTO;
import com.clinica.pago.service.PagoService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(PagoController.class)
class PagoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private PagoService pagoService;

    private PagoResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        responseDTO = new PagoResponseDTO(
            1L,
            "PAY-123456",
            10L,
            "188663338",
            "Juan Pérez",
            "juan@nutrivida.cl",
            "RES-001",
            2L,
            "NUT-DEP",
            "Nutrición Deportiva",
            "Debito",
            "4321",
            35000,
            "Aprobado",
            "Pago registrado en el portal de simulación",
            LocalDate.of(2026, 11, 23),
            LocalDateTime.now()
        );
    }

    @Test
    void listar_debeRetornar200YLista() throws Exception {
        when(pagoService.listarPagos()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/pagos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numeroComprobante").value("PAY-123456"));
    }

    @Test
    void buscarPorId_debeRetornar200() throws Exception {
        when(pagoService.buscarPorId(1L)).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(get("/api/pagos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monto").value(35000));
    }

    @Test
    void buscarPorComprobante_debeRetornar200() throws Exception {
        when(pagoService.buscarPorComprobante("PAY-123456")).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(get("/api/pagos/comprobante/PAY-123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rutPaciente").value("188663338"));
    }

    @Test
    void listarPorUsuario_debeRetornar200() throws Exception {
        when(pagoService.listarPorUsuario(10L)).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/pagos/usuario/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].usuarioId").value(10L));
    }

    @Test
    void listarPorRut_debeRetornar200() throws Exception {
        when(pagoService.listarPorRut("188663338")).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/pagos/rut/188663338"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rutPaciente").value("188663338"));
    }

    @Test
    void listarPorEstado_debeRetornar200() throws Exception {
        when(pagoService.listarPorEstado("Aprobado")).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/pagos/estado/Aprobado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("Aprobado"));
    }

    @Test
    void registrarPago_debeRetornar201() throws Exception {
        PagoRequestDTO request = new PagoRequestDTO();
        request.setUsuarioId(10L);
        request.setRutPaciente("188663338");
        request.setTitular("Juan Pérez");
        request.setCorreo("juan@nutrivida.cl");
        request.setIdServicio(2L);
        request.setCodigoServicio("NUT-DEP");
        request.setServicioNombre("Nutrición Deportiva");
        request.setMetodoPago("Debito");
        request.setUltimos4Digitos("4321");
        request.setMonto(35000);

        when(pagoService.registrarPago(any(PagoRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroComprobante").value("PAY-123456"));
    }

    @Test
    void cambiarEstado_debeRetornar200() throws Exception {
        when(pagoService.cambiarEstado(1L, "Rechazado")).thenReturn(responseDTO);

        mockMvc.perform(patch("/api/pagos/1/estado")
                        .param("estado", "Rechazado"))
                .andExpect(status().isOk());
    }

    @Test
    void anularPago_debeRetornar200() throws Exception {
        when(pagoService.anularPago(1L)).thenReturn(responseDTO);

        mockMvc.perform(patch("/api/pagos/1/anular"))
                .andExpect(status().isOk());
    }
}
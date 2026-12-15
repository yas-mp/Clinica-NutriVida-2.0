package com.clinica.reservas.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

import com.clinica.reservas.dto.ReservaResponseDTO;
import com.clinica.reservas.service.ReservaService;

@WebMvcTest(ReservaController.class)
class ReservaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReservaService reservaService;

    private ReservaResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        responseDTO = new ReservaResponseDTO(
            1L,
            "188663338",
            "Evaluación Nutricional",
            "Dra. Camila Soto",
            "Control mensual",
            LocalDate.of(2026, 12, 1),
            "10:00",
            "Pendiente",
            true,
            LocalDateTime.now()
        );
    }

    @Test
    void listar_debeRetornar200YLista() throws Exception {
        when(reservaService.listarReservas()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/reservas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].rutPaciente").value("188663338"));
    }

    @Test
    void buscarReservaPorId_debeRetornar200() throws Exception {
        when(reservaService.buscarPorId(1L)).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(get("/api/reservas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profesional").value("Dra. Camila Soto"));
    }

    @Test
    void listarPorPaciente_debeRetornar200() throws Exception {
        when(reservaService.listarPorPaciente("188663338")).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/reservas/paciente/188663338"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rutPaciente").value("188663338"));
    }

    @Test
    void listarPorProfesional_debeRetornar200() throws Exception {
        when(reservaService.listarPorProfesional("Dra. Camila Soto")).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/reservas/profesional/Dra. Camila Soto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].servicio").value("Evaluación Nutricional"));
    }

    @Test
    void crearReserva_debeRetornar201() throws Exception {
        String jsonBody = """
            {
                "rutPaciente": "188663338",
                "servicio": "Evaluación Nutricional",
                "profesional": "Dra. Camila Soto",
                "motivo": "Control mensual",
                "fecha": "2026-12-01",
                "hora": "10:00:00"
            }
            """;

        when(reservaService.crearReserva(any())).thenReturn(responseDTO);

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void reprogramarReserva_debeRetornar200() throws Exception {
        String jsonBody = """
            {
                "rutPaciente": "188663338",
                "servicio": "Plan Deportivo",
                "profesional": "Dra. Camila Soto",
                "motivo": "Cambio de fecha",
                "fecha": "2026-12-05",
                "hora": "11:30:00"
            }
            """;

        when(reservaService.reprogramarReserva(eq(1L), any())).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(put("/api/reservas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void cambiarEstado_debeRetornar200() throws Exception {
        ReservaResponseDTO confirmada = new ReservaResponseDTO(
            1L, "188663338", "Evaluación Nutricional", "Dra. Camila Soto",
            "Control mensual", LocalDate.of(2026, 12, 1), "10:00",
            "Confirmada", true, LocalDateTime.now()
        );
        when(reservaService.cambiarEstado(1L, "Confirmada")).thenReturn(confirmada);

        mockMvc.perform(patch("/api/reservas/1/estado")
                        .param("estado", "Confirmada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Confirmada"));
    }
}
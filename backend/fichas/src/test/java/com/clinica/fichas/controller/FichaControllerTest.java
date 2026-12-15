package com.clinica.fichas.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

import com.clinica.fichas.dto.FichaClinicaRequestDTO;
import com.clinica.fichas.dto.FichaClinicaResponseDTO;
import com.clinica.fichas.service.FichaClinicaService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(FichaClinicaController.class)
class FichaClinicaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private FichaClinicaService fichaClinicaService;

    private FichaClinicaResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        responseDTO = new FichaClinicaResponseDTO(
            1L,
            "188663338",
            LocalDate.of(2026, 11, 23),
            70.5,
            172.0,
            82.0,
            23.8,
            "Plan equilibrado",
            "Control registrado digitalmente",
            "Camila Soto",
            LocalDateTime.now()
        );
    }

    @Test
    void listar_debeRetornar200YLista() throws Exception {
        when(fichaClinicaService.listarFichas()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/fichas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].rutPaciente").value("188663338"));
    }

    @Test
    void buscarPorId_debeRetornar200() throws Exception {
        when(fichaClinicaService.buscarPorId(1L)).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(get("/api/fichas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imc").value(23.8));
    }

    @Test
    void listarPorPaciente_debeRetornar200() throws Exception {
        when(fichaClinicaService.listarPorPaciente("188663338")).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/fichas/paciente/188663338"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nutricionista").value("Camila Soto"));
    }

    @Test
    void listarPorNutricionista_debeRetornar200() throws Exception {
        when(fichaClinicaService.listarPorNutricionista("Camila Soto")).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/fichas/nutricionista/Camila Soto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rutPaciente").value("188663338"));
    }

    @Test
    void crearFicha_debeRetornar201() throws Exception {
        FichaClinicaRequestDTO request = new FichaClinicaRequestDTO();
        request.setRutPaciente("188663338");
        request.setPesoKg(70.5);
        request.setTallaCm(172.0);
        request.setCinturaCm(82.0);
        request.setPlanAlimenticio("Plan equilibrado");
        request.setNutricionista("Camila Soto");

        when(fichaClinicaService.crearFicha(any(FichaClinicaRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/fichas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void actualizarFicha_debeRetornar200() throws Exception {
        FichaClinicaRequestDTO request = new FichaClinicaRequestDTO();
        request.setRutPaciente("188663338");
        request.setPesoKg(69.0);
        request.setTallaCm(172.0);
        request.setCinturaCm(80.5);
        request.setPlanAlimenticio("Plan actualizado");
        request.setNutricionista("Camila Soto");

        when(fichaClinicaService.actualizarFicha(eq(1L), any(FichaClinicaRequestDTO.class)))
                .thenReturn(Optional.of(responseDTO));

        mockMvc.perform(put("/api/fichas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }
}
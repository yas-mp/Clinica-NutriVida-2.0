package com.clinica.servicios.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.clinica.servicios.Dtos.TipoServicioResponseDTO;
import com.clinica.servicios.service.TipoServicioService;

@ExtendWith(MockitoExtension.class)
class TipoServicioControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TipoServicioService tipoServicioService;

    @InjectMocks
    private TipoServicioController tipoServicioController;

    private TipoServicioResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(tipoServicioController).build();
        responseDTO = new TipoServicioResponseDTO(1L, "Evaluación", "Consultas iniciales de diagnóstico");
    }

    @Test
    void listar_debeRetornar200YLista() throws Exception {
        when(tipoServicioService.listarTipos()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/tipos-servicio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].nombreTipo").value("Evaluación"));
    }

    @Test
    void obtenerPorId_debeRetornar200() throws Exception {
        when(tipoServicioService.obtenerPorId(1L)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/tipos-servicio/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descripcion").value("Consultas iniciales de diagnóstico"));
    }

    @Test
    void crear_debeRetornar201() throws Exception {
        String jsonBody = """
            {
                "nombreTipo": "Evaluación",
                "descripcion": "Consultas iniciales de diagnóstico"
            }
            """;

        when(tipoServicioService.crearTipo(any())).thenReturn(responseDTO);

        mockMvc.perform(post("/api/tipos-servicio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombreTipo").value("Evaluación"));
    }

    @Test
    void actualizar_debeRetornar200() throws Exception {
        String jsonBody = """
            {
                "nombreTipo": "Evaluación Actualizada",
                "descripcion": "Nueva descripción"
            }
            """;

        when(tipoServicioService.actualizarTipo(eq(1L), any())).thenReturn(responseDTO);

        mockMvc.perform(put("/api/tipos-servicio/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void eliminar_debeRetornar204() throws Exception {
        doNothing().when(tipoServicioService).eliminarTipo(1L);

        mockMvc.perform(delete("/api/tipos-servicio/1"))
                .andExpect(status().isNoContent());
    }
}
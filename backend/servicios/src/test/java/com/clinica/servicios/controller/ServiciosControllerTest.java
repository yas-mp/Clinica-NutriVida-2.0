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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.clinica.servicios.Dtos.ServicioRequestDTO;
import com.clinica.servicios.Dtos.ServicioResponseDTO;
import com.clinica.servicios.service.ServicioService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(ServicioController.class)
class ServicioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private ServicioService servicioService;

    private ServicioResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        responseDTO = new ServicioResponseDTO(
            1L,
            "NUT-01",
            "Evaluación Nutricional Integral",
            "Evaluación",
            1L,
            "45 min",
            "Presencial",
            "Dra. Camila Soto",
            35000,
            "Evaluación completa",
            "img1.jpg"
        );
    }

    @Test
    void listarServicios_sinParametros_debeRetornar200() throws Exception {
        when(servicioService.listarServicios(null, null)).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/servicios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("NUT-01"))
                .andExpect(jsonPath("$[0].nombre").value("Evaluación Nutricional Integral"));
    }

    @Test
    void listarServicios_conFiltros_debeRetornar200() throws Exception {
        when(servicioService.listarServicios("nut", "Evaluación")).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/servicios")
                        .param("busqueda", "nut")
                        .param("tipo", "Evaluación"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    void obtenerDetalle_debeRetornar200() throws Exception {
        when(servicioService.obtenerPorId(1L)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/servicios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(35000));
    }

    @Test
    void crear_debeRetornar201() throws Exception {
        ServicioRequestDTO request = new ServicioRequestDTO();
        request.setCodigo("NUT-01");
        request.setNombre("Evaluación Nutricional Integral");
        request.setDuracion("45 min");
        request.setModalidad("Presencial");
        request.setProfesional("Dra. Camila Soto");
        request.setPrecio(35000);
        request.setDescripcion("Evaluación completa");
        request.setImagen("img1.jpg");
        request.setTipoId(1L);

        when(servicioService.crearServicio(any(ServicioRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/servicios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("NUT-01"));
    }

    @Test
    void actualizar_debeRetornar200() throws Exception {
        ServicioRequestDTO request = new ServicioRequestDTO();
        request.setCodigo("NUT-01");
        request.setNombre("Evaluación Actualizada");
        request.setDuracion("60 min");
        request.setModalidad("Online");
        request.setProfesional("Dra. Camila Soto");
        request.setPrecio(38000);
        request.setDescripcion("Evaluación actualizada");
        request.setImagen("img2.jpg");
        request.setTipoId(1L);

        when(servicioService.actualizarServicio(eq(1L), any(ServicioRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(put("/api/servicios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void eliminar_debeRetornar204() throws Exception {
        doNothing().when(servicioService).eliminarServicio(1L);

        mockMvc.perform(delete("/api/servicios/1"))
                .andExpect(status().isNoContent());
    }
}
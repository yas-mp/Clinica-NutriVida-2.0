package com.clinica.usuarios.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

import com.clinica.usuarios.Dtos.RolUsuarioResponseDTO;
import com.clinica.usuarios.service.RolUsuarioService;

@ExtendWith(MockitoExtension.class)
class RolUsuarioControllerTest {

    private MockMvc mockMvc;

    @Mock
    private RolUsuarioService rolUsuarioService;

    @InjectMocks
    private RolUsuarioController rolUsuarioController;

    private RolUsuarioResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(rolUsuarioController).build();
        responseDTO = new RolUsuarioResponseDTO(1L, "ADMINISTRADOR", "Gestión completa del sistema");
    }
    @Test
    void listarRoles_debeRetornar200YLista() throws Exception {
        when(rolUsuarioService.listarRoles()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].nombreRol").value("ADMINISTRADOR"));
    }

    @Test
    void crearRol_debeRetornar201() throws Exception {
        String jsonBody = """
            {
                "nombreRol": "ADMINISTRADOR",
                "descripcion": "Gestión completa del sistema"
            }
            """;

        when(rolUsuarioService.crearRol(any())).thenReturn(responseDTO);

        mockMvc.perform(post("/api/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nombreRol").value("ADMINISTRADOR"));
    }
}
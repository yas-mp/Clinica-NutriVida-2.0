package com.clinica.usuarios.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.clinica.usuarios.Dtos.UsuarioResponseDTO;
import com.clinica.usuarios.service.UsuarioService;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private UsuarioController usuarioController;

    private UsuarioResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(usuarioController).build();

        responseDTO = new UsuarioResponseDTO(
            1L,
            "18.866.333-8",
            "Juan",
            "Pérez",
            "juan@nutrivida.cl",
            "Providencia",
            "Metropolitana",
            true,
            "PACIENTE"
        );
    }

    @Test
    void listar_debeRetornar200YLista() throws Exception {
        when(usuarioService.listarUsuarios()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].correo").value("juan@nutrivida.cl"));
    }

    @Test
    void buscarUsuarioPorId_debeRetornar200() throws Exception {
        when(usuarioService.buscarPorId(1L)).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(get("/api/usuarios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rut").value("18.866.333-8"));
    }

    @Test
    void crearUsuario_debeRetornar201() throws Exception {
        String jsonBody = """
            {
                "rut": "18.866.333-8",
                "nombres": "Juan",
                "apellidos": "Pérez",
                "correo": "juan@nutrivida.cl",
                "password": "123456",
                "comuna": "Providencia",
                "region": "Metropolitana"
            }
            """;

        when(usuarioService.crearUsuario(any())).thenReturn(responseDTO);

        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void actualizarUsuario_debeRetornar200() throws Exception {
        String jsonBody = """
            {
                "rut": "18.866.333-8",
                "nombres": "Juan Carlos",
                "apellidos": "Pérez",
                "correo": "juan@nutrivida.cl",
                "password": "123456",
                "comuna": "Santiago",
                "region": "Metropolitana",
                "rolId": 1
            }
            """;

        when(usuarioService.actualizarUsuario(eq(1L), any())).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(put("/api/usuarios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("juan@nutrivida.cl"));
    }

    @Test
    void cambiarEstado_debeRetornar200() throws Exception {
        UsuarioResponseDTO inactivo = new UsuarioResponseDTO(
            1L, "18.866.333-8", "Juan", "Pérez", "juan@nutrivida.cl",
            "Providencia", "Metropolitana", false, "PACIENTE"
        );
        when(usuarioService.cambiarEstado(1L, false)).thenReturn(inactivo);

        mockMvc.perform(patch("/api/usuarios/1/estado")
                        .param("activo", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));
    }

    @Test
    void login_debeRetornar200() throws Exception {
        String jsonBody = """
            {
                "correo": "juan@nutrivida.cl",
                "password": "Password123"
            }
            """;

        when(usuarioService.login("juan@nutrivida.cl", "Password123")).thenReturn(responseDTO);

        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("PACIENTE"));
    }

    @Test
    void cambiarRol_debeRetornar200() throws Exception {
        UsuarioResponseDTO admin = new UsuarioResponseDTO(
            1L, "18.866.333-8", "Juan", "Pérez", "juan@nutrivida.cl",
            "Providencia", "Metropolitana", true, "ADMIN"
        );
        when(usuarioService.cambiarRol(1L, 2L)).thenReturn(admin);

        mockMvc.perform(patch("/api/usuarios/1/rol")
                        .param("rolId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    void eliminarUsuario_debeRetornar204() throws Exception {
        doNothing().when(usuarioService).eliminarUsuario(1L);

        mockMvc.perform(delete("/api/usuarios/1"))
                .andExpect(status().isNoContent());
    }
}
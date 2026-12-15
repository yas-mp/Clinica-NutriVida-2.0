package cl.contacto.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import cl.contacto.dto.ContactoRequestDTO;
import cl.contacto.dto.ContactoResponseDTO;
import cl.contacto.dto.ContactoRespuestaRequestDTO;
import cl.contacto.service.ContactoService;

@WebMvcTest(ContactoController.class)
class ContactoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private ContactoService contactoService;

    private ContactoResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        responseDTO = new ContactoResponseDTO(
            1L,
            "Juan Pérez",
            "juan@nutrivida.cl",
            "+56912345678",
            "Consulta nutricional",
            "Quisiera agendar evaluación.",
            false,
            "Pendiente",
            null,
            LocalDateTime.now(),
            null,
            new ArrayList<>()
        );
    }

    @Test
    void listar_debeRetornar200YLista() throws Exception {
        when(contactoService.listarMensajes()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/contactos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].nombre").value("Juan Pérez"));
    }

    @Test
    void buscarPorId_debeRetornar200() throws Exception {
        when(contactoService.buscarPorId(1L)).thenReturn(Optional.of(responseDTO));

        mockMvc.perform(get("/api/contactos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("juan@nutrivida.cl"));
    }

    @Test
    void listarPorEstado_debeRetornar200() throws Exception {
        when(contactoService.listarPorEstado("Pendiente")).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/contactos/estado/Pendiente"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("Pendiente"));
    }

    @Test
    void listarNoLeidos_debeRetornar200() throws Exception {
        when(contactoService.listarNoLeidos()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/api/contactos/no-leidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].leido").value(false));
    }

    @Test
    void crearMensaje_debeRetornar201() throws Exception {
        ContactoRequestDTO request = new ContactoRequestDTO();
        request.setNombre("Juan Pérez");
        request.setCorreo("juan@nutrivida.cl");
        request.setMensaje("Quisiera agendar evaluación.");

        when(contactoService.crearMensaje(any(ContactoRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/contactos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void marcarLeido_debeRetornar200() throws Exception {
        ContactoResponseDTO actualizado = new ContactoResponseDTO(
            1L, "Juan Pérez", "juan@nutrivida.cl", null, "Consulta",
            "Mensaje", true, "Leído", null, LocalDateTime.now(), null, new ArrayList<>()
        );
        when(contactoService.marcarLeido(1L, true)).thenReturn(actualizado);

        mockMvc.perform(patch("/api/contactos/1/leido")
                        .param("leido", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.leido").value(true))
                .andExpect(jsonPath("$.estado").value("Leído"));
    }

    @Test
    void cambiarEstado_debeRetornar200() throws Exception {
        ContactoResponseDTO actualizado = new ContactoResponseDTO(
            1L, "Juan Pérez", "juan@nutrivida.cl", null, "Consulta",
            "Mensaje", true, "Respondido", null, LocalDateTime.now(), null, new ArrayList<>()
        );
        when(contactoService.cambiarEstado(1L, "Respondido")).thenReturn(actualizado);

        mockMvc.perform(patch("/api/contactos/1/estado")
                        .param("estado", "Respondido"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Respondido"));
    }

    @Test
    void responderMensaje_debeRetornar200() throws Exception {
        ContactoRespuestaRequestDTO respuestaReq = new ContactoRespuestaRequestDTO();
        respuestaReq.setRespuesta("Hola Juan, te esperamos mañana.");

        ContactoResponseDTO respondido = new ContactoResponseDTO(
            1L, "Juan Pérez", "juan@nutrivida.cl", null, "Consulta",
            "Mensaje", true, "Respondido", "Hola Juan, te esperamos mañana.",
            LocalDateTime.now(), LocalDateTime.now(), new ArrayList<>()
        );
        when(contactoService.responderMensaje(eq(1L), any(ContactoRespuestaRequestDTO.class)))
                .thenReturn(respondido);

        mockMvc.perform(patch("/api/contactos/1/respuesta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(respuestaReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.respuesta").value("Hola Juan, te esperamos mañana."));
    }

    @Test
    void eliminarMensaje_debeRetornar204() throws Exception {
        doNothing().when(contactoService).eliminarMensaje(1L);

        mockMvc.perform(delete("/api/contactos/1"))
                .andExpect(status().isNoContent());
    }
}
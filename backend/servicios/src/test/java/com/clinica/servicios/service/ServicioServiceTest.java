package com.clinica.servicios.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import com.clinica.servicios.Dtos.ServicioRequestDTO;
import com.clinica.servicios.Dtos.ServicioResponseDTO;
import com.clinica.servicios.model.Servicio;
import com.clinica.servicios.model.TipoServicio;
import com.clinica.servicios.repository.ServicioRepository;
import com.clinica.servicios.repository.TipoServicioRepository;

@ExtendWith(MockitoExtension.class)
class ServicioServiceTest {

    @Mock
    private ServicioRepository servicioRepository;

    @Mock
    private TipoServicioRepository tipoServicioRepository;

    @InjectMocks
    private ServicioService servicioService;

    private TipoServicio tipoBase;
    private Servicio servicioBase;

    @BeforeEach
    void setUp() {
        tipoBase = new TipoServicio();
        tipoBase.setId(1L);
        tipoBase.setNombreTipo("Evaluación");

        servicioBase = new Servicio(
                1L,
                "NUT-01",
                "Evaluación Nutricional Integral",
                "45 min",
                "Presencial",
                "Dra. Camila Soto",
                35000,
                "Evaluación completa",
                "img1.jpg",
                tipoBase
        );
    }

    @Test
    void listarServicios_sinFiltros_debeRetornarTodos() {
        when(servicioRepository.findAll(any(Sort.class))).thenReturn(List.of(servicioBase));

        List<ServicioResponseDTO> resultado = servicioService.listarServicios(null, null);

        assertEquals(1, resultado.size());
        assertEquals("NUT-01", resultado.get(0).getCodigo());
        assertEquals("Evaluación", resultado.get(0).getTipo());
    }

    @Test
    void listarServicios_conFiltroTextoYTipoTodos_debeFiltrarCorrectamente() {
        Servicio sinTipo = new Servicio(2L, "DEP-02", "Plan Deportivo", "60 min", "Online", "Dr. Luis", 40000, "Desc", "img2.jpg", null);
        when(servicioRepository.findAll(any(Sort.class))).thenReturn(List.of(servicioBase, sinTipo));

        List<ServicioResponseDTO> porNombre = servicioService.listarServicios("deportivo", "todos");
        assertEquals(1, porNombre.size());
        assertEquals("DEP-02", porNombre.get(0).getCodigo());
        assertNull(porNombre.get(0).getTipo());

        List<ServicioResponseDTO> porCodigo = servicioService.listarServicios("nut-01", "evaluación");
        assertEquals(1, porCodigo.size());
        assertEquals("NUT-01", porCodigo.get(0).getCodigo());

        List<ServicioResponseDTO> sinCoincidencia = servicioService.listarServicios("inexistente", "evaluación");
        assertTrue(sinCoincidencia.isEmpty());
    }

    @Test
    void obtenerPorId_cuandoExiste_debeRetornarDTO() {
        when(servicioRepository.findById(1L)).thenReturn(Optional.of(servicioBase));

        ServicioResponseDTO resultado = servicioService.obtenerPorId(1L);

        assertEquals(1L, resultado.getId());
        assertEquals("Evaluación Nutricional Integral", resultado.getNombre());
    }

    @Test
    void obtenerPorId_cuandoNoExiste_debeLanzarExcepcion() {
        when(servicioRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> servicioService.obtenerPorId(99L));
        assertTrue(ex.getMessage().contains("99"));
    }

    @Test
    void crearServicio_cuandoDatosValidos_debeGuardarYRetornarDTO() {
        ServicioRequestDTO dto = construirRequest("  nut-03 ", 1L);

        when(servicioRepository.findByCodigoIgnoreCase("NUT-03")).thenReturn(Optional.empty());
        when(tipoServicioRepository.findById(1L)).thenReturn(Optional.of(tipoBase));
        when(servicioRepository.save(any(Servicio.class))).thenAnswer(inv -> {
            Servicio s = inv.getArgument(0);
            s.setId(10L);
            return s;
        });

        ServicioResponseDTO creado = servicioService.crearServicio(dto);

        assertEquals(10L, creado.getId());
        assertEquals("NUT-03", creado.getCodigo());
        assertEquals(1L, creado.getTipoId());
    }

    @Test
    void crearServicio_cuandoCodigoDuplicado_debeLanzarExcepcion() {
        ServicioRequestDTO dto = construirRequest("NUT-01", 1L);
        when(servicioRepository.findByCodigoIgnoreCase("NUT-01")).thenReturn(Optional.of(servicioBase));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> servicioService.crearServicio(dto));
        assertTrue(ex.getMessage().contains("Ya existe un servicio"));
        verify(servicioRepository, never()).save(any());
    }

    @Test
    void crearServicio_cuandoTipoNoExiste_debeLanzarExcepcion() {
        ServicioRequestDTO dto = construirRequest("NUT-09", 99L);
        when(servicioRepository.findByCodigoIgnoreCase("NUT-09")).thenReturn(Optional.empty());
        when(tipoServicioRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> servicioService.crearServicio(dto));
        assertTrue(ex.getMessage().contains("Tipo de servicio no encontrado"));
    }

    @Test
    void actualizarServicio_cuandoMismoCodigoMismoId_debeActualizar() {
        ServicioRequestDTO dto = construirRequest("NUT-01", 1L);

        when(servicioRepository.findById(1L)).thenReturn(Optional.of(servicioBase));
        when(servicioRepository.findByCodigoIgnoreCase("NUT-01")).thenReturn(Optional.of(servicioBase));
        when(tipoServicioRepository.findById(1L)).thenReturn(Optional.of(tipoBase));
        when(servicioRepository.save(any(Servicio.class))).thenAnswer(inv -> inv.getArgument(0));

        ServicioResponseDTO actualizado = servicioService.actualizarServicio(1L, dto);

        assertEquals("NUT-01", actualizado.getCodigo());
        assertEquals("Consulta Nueva", actualizado.getNombre());
    }

    @Test
    void actualizarServicio_cuandoCodigoPerteneceAOtroId_debeLanzarExcepcion() {
        Servicio otroServicio = new Servicio(2L, "NUT-02", "Otro", "30 min", "Online", "Dr", 20000, "D", "i.jpg", tipoBase);
        ServicioRequestDTO dto = construirRequest("NUT-02", 1L);

        when(servicioRepository.findById(1L)).thenReturn(Optional.of(servicioBase));
        when(servicioRepository.findByCodigoIgnoreCase("NUT-02")).thenReturn(Optional.of(otroServicio));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> servicioService.actualizarServicio(1L, dto));
        assertTrue(ex.getMessage().contains("Ya existe un servicio"));
        verify(servicioRepository, never()).save(any());
    }

    @Test
    void eliminarServicio_cuandoExiste_debeEliminar() {
        when(servicioRepository.findById(1L)).thenReturn(Optional.of(servicioBase));

        servicioService.eliminarServicio(1L);

        verify(servicioRepository).delete(servicioBase);
    }

    @Test
    void eliminarServicio_cuandoNoExiste_debeLanzarExcepcion() {
        when(servicioRepository.findById(50L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> servicioService.eliminarServicio(50L));
        verify(servicioRepository, never()).delete(any());
    }

    private ServicioRequestDTO construirRequest(String codigo, Long tipoId) {
        ServicioRequestDTO dto = new ServicioRequestDTO();
        dto.setCodigo(codigo);
        dto.setNombre("  Consulta Nueva  ");
        dto.setDuracion(" 45 min ");
        dto.setModalidad(" Online ");
        dto.setProfesional(" Dra. Camila Soto ");
        dto.setPrecio(30000);
        dto.setDescripcion(" Descripción ");
        dto.setImagen(" img.jpg ");
        dto.setTipoId(tipoId);
        return dto;
    }
}
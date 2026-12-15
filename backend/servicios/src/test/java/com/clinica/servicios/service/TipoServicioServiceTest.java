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

import com.clinica.servicios.Dtos.TipoServicioRequestDTO;
import com.clinica.servicios.Dtos.TipoServicioResponseDTO;
import com.clinica.servicios.model.TipoServicio;
import com.clinica.servicios.repository.ServicioRepository;
import com.clinica.servicios.repository.TipoServicioRepository;

@ExtendWith(MockitoExtension.class)
class TipoServicioServiceTest {

    @Mock
    private TipoServicioRepository tipoServicioRepository;

    @Mock
    private ServicioRepository servicioRepository;

    @InjectMocks
    private TipoServicioService tipoServicioService;

    private TipoServicio tipoBase;

    @BeforeEach
    void setUp() {
        tipoBase = new TipoServicio(1L, "Evaluación", "Consultas iniciales de diagnóstico");
    }

    @Test
    void listarTipos_debeRetornarListaDTO() {
        when(tipoServicioRepository.findAll(any(Sort.class))).thenReturn(List.of(tipoBase));

        List<TipoServicioResponseDTO> resultado = tipoServicioService.listarTipos();

        assertEquals(1, resultado.size());
        assertEquals("Evaluación", resultado.get(0).getNombreTipo());
        verify(tipoServicioRepository).findAll(any(Sort.class));
    }

    @Test
    void obtenerPorId_cuandoExiste_debeRetornarDTO() {
        when(tipoServicioRepository.findById(1L)).thenReturn(Optional.of(tipoBase));

        TipoServicioResponseDTO resultado = tipoServicioService.obtenerPorId(1L);

        assertEquals(1L, resultado.getId());
        assertEquals("Evaluación", resultado.getNombreTipo());
    }

    @Test
    void obtenerPorId_cuandoNoExiste_debeLanzarExcepcion() {
        when(tipoServicioRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> tipoServicioService.obtenerPorId(99L));
        assertTrue(ex.getMessage().contains("99"));
    }

    @Test
    void crearTipo_cuandoNombreDisponible_debeGuardarYRetornarDTO() {
        TipoServicioRequestDTO dto = new TipoServicioRequestDTO();
        dto.setNombreTipo("  Plan Deportivo  ");
        dto.setDescripcion("  Planes para deportistas  ");

        when(tipoServicioRepository.findByNombreTipoIgnoreCase("Plan Deportivo")).thenReturn(Optional.empty());
        when(tipoServicioRepository.save(any(TipoServicio.class))).thenAnswer(inv -> {
            TipoServicio t = inv.getArgument(0);
            t.setId(5L);
            return t;
        });

        TipoServicioResponseDTO creado = tipoServicioService.crearTipo(dto);

        assertEquals(5L, creado.getId());
        assertEquals("Plan Deportivo", creado.getNombreTipo());
        assertEquals("Planes para deportistas", creado.getDescripcion());
    }

    @Test
    void crearTipo_cuandoNombreYaExiste_debeLanzarExcepcion() {
        TipoServicioRequestDTO dto = new TipoServicioRequestDTO();
        dto.setNombreTipo("Evaluación");
        dto.setDescripcion("Desc");

        when(tipoServicioRepository.findByNombreTipoIgnoreCase("Evaluación")).thenReturn(Optional.of(tipoBase));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> tipoServicioService.crearTipo(dto));
        assertTrue(ex.getMessage().contains("ya existe"));
        verify(tipoServicioRepository, never()).save(any());
    }

    @Test
    void actualizarTipo_cuandoMismoNombreMismoId_debeActualizar() {
        TipoServicioRequestDTO dto = new TipoServicioRequestDTO();
        dto.setNombreTipo("  Evaluación  ");
        dto.setDescripcion("  Nueva descripción  ");

        when(tipoServicioRepository.findById(1L)).thenReturn(Optional.of(tipoBase));
        when(tipoServicioRepository.findByNombreTipoIgnoreCase("Evaluación")).thenReturn(Optional.of(tipoBase));
        when(tipoServicioRepository.save(any(TipoServicio.class))).thenAnswer(inv -> inv.getArgument(0));

        TipoServicioResponseDTO actualizado = tipoServicioService.actualizarTipo(1L, dto);

        assertEquals("Evaluación", actualizado.getNombreTipo());
        assertEquals("Nueva descripción", actualizado.getDescripcion());
    }

    @Test
    void actualizarTipo_cuandoNombrePerteneceAOtroId_debeLanzarExcepcion() {
        TipoServicio otroTipo = new TipoServicio(2L, "Control", "Controles mensuales");
        TipoServicioRequestDTO dto = new TipoServicioRequestDTO();
        dto.setNombreTipo("Control");
        dto.setDescripcion("Desc");

        when(tipoServicioRepository.findById(1L)).thenReturn(Optional.of(tipoBase));
        when(tipoServicioRepository.findByNombreTipoIgnoreCase("Control")).thenReturn(Optional.of(otroTipo));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> tipoServicioService.actualizarTipo(1L, dto));
        assertTrue(ex.getMessage().contains("ya existe"));
        verify(tipoServicioRepository, never()).save(any());
    }

    @Test
    void eliminarTipo_cuandoNoTieneServiciosAsociados_debeEliminar() {
        when(tipoServicioRepository.findById(1L)).thenReturn(Optional.of(tipoBase));
        when(servicioRepository.existsByTipo_Id(1L)).thenReturn(false);

        tipoServicioService.eliminarTipo(1L);

        verify(tipoServicioRepository).delete(tipoBase);
    }

    @Test
    void eliminarTipo_cuandoTieneServiciosAsociados_debeLanzarExcepcion() {
        when(tipoServicioRepository.findById(1L)).thenReturn(Optional.of(tipoBase));
        when(servicioRepository.existsByTipo_Id(1L)).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> tipoServicioService.eliminarTipo(1L));
        assertTrue(ex.getMessage().contains("tiene servicios asociados"));
        verify(tipoServicioRepository, never()).delete(any());
    }
}
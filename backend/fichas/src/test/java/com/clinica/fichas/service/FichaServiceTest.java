package com.clinica.fichas.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.fichas.dto.FichaClinicaRequestDTO;
import com.clinica.fichas.dto.FichaClinicaResponseDTO;
import com.clinica.fichas.model.FichaClinica;
import com.clinica.fichas.repository.FichaClinicaRepository;

@ExtendWith(MockitoExtension.class)
class FichaClinicaServiceTest {

    @Mock
    private FichaClinicaRepository fichaClinicaRepository;

    @InjectMocks
    private FichaClinicaService fichaClinicaService;

    private FichaClinica fichaBase;

    @BeforeEach
    void setUp() {
        fichaBase = new FichaClinica();
        fichaBase.setId(1L);
        fichaBase.setRutPaciente("12345678K");
        fichaBase.setFecha(LocalDate.of(2026, 11, 20));
        fichaBase.setPesoKg(70.0);
        fichaBase.setTallaCm(175.0);
        fichaBase.setCinturaCm(82.5);
        fichaBase.setImc(22.9);
        fichaBase.setPlanAlimenticio("Dieta hipocalórica");
        fichaBase.setObservaciones("Buen progreso");
        fichaBase.setNutricionista("Dra. Ana Silva");
        fichaBase.setFechaCreacion(LocalDateTime.now());
    }

    @Test
    void listarFichas_debeRetornarListaDTO() {
        when(fichaClinicaRepository.findAll()).thenReturn(List.of(fichaBase));

        List<FichaClinicaResponseDTO> resultado = fichaClinicaService.listarFichas();

        assertEquals(1, resultado.size());
        assertEquals("12345678K", resultado.get(0).getRutPaciente());
        verify(fichaClinicaRepository).findAll();
    }

    @Test
    void buscarPorId_cuandoExiste_debeRetornarDTO() {
        when(fichaClinicaRepository.findById(1L)).thenReturn(Optional.of(fichaBase));

        Optional<FichaClinicaResponseDTO> resultado = fichaClinicaService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(22.9, resultado.get().getImc());
    }

    @Test
    void buscarPorId_cuandoNoExiste_debeLanzarExcepcion() {
        when(fichaClinicaRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> fichaClinicaService.buscarPorId(99L));
        assertTrue(ex.getMessage().contains("99"));
    }

    @Test
    void listarPorPaciente_debeLimpiarRutYConsultar() {
        when(fichaClinicaRepository.findByRutPacienteOrderByFechaDesc("12345678K"))
                .thenReturn(List.of(fichaBase));

        List<FichaClinicaResponseDTO> resultado = fichaClinicaService.listarPorPaciente("12.345.678-k");

        assertEquals(1, resultado.size());
        verify(fichaClinicaRepository).findByRutPacienteOrderByFechaDesc("12345678K");
    }

    @Test
    void listarPorPaciente_cuandoRutEsNulo_debeConsultarConNull() {
        when(fichaClinicaRepository.findByRutPacienteOrderByFechaDesc(null)).thenReturn(List.of());

        List<FichaClinicaResponseDTO> resultado = fichaClinicaService.listarPorPaciente(null);

        assertTrue(resultado.isEmpty());
    }

    @Test
    void listarPorNutricionista_debeRetornarFichas() {
        when(fichaClinicaRepository.findByNutricionistaOrderByFechaDesc("Dra. Ana Silva"))
                .thenReturn(List.of(fichaBase));

        List<FichaClinicaResponseDTO> resultado = fichaClinicaService.listarPorNutricionista("Dra. Ana Silva");

        assertEquals(1, resultado.size());
        assertEquals("Dra. Ana Silva", resultado.get(0).getNutricionista());
    }

    @Test
    void crearFicha_conDatosCompletos_debeCalcularImcYLimpiarRut() {
        FichaClinicaRequestDTO dto = new FichaClinicaRequestDTO();
        dto.setRutPaciente("18.765.432-k");
        dto.setFecha(LocalDate.of(2026, 11, 23));
        dto.setPesoKg(80.0);
        dto.setTallaCm(160.0);
        dto.setCinturaCm(90.5);
        dto.setPlanAlimenticio("Plan deportivo");
        dto.setObservaciones("Paciente deportista");
        dto.setNutricionista("Dra. Ana Silva");

        when(fichaClinicaRepository.save(any(FichaClinica.class))).thenAnswer(inv -> {
            FichaClinica f = inv.getArgument(0);
            f.setId(10L);
            return f;
        });

        FichaClinicaResponseDTO creada = fichaClinicaService.crearFicha(dto);

        assertEquals(10L, creada.getId());
        assertEquals("18765432K", creada.getRutPaciente());
        assertEquals(31.2, creada.getImc());
        assertEquals("Paciente deportista", creada.getObservaciones());
    }

    @Test
    void crearFicha_sinFechaNiObservaciones_debeAsignarValoresPorDefecto() {
        FichaClinicaRequestDTO dto = new FichaClinicaRequestDTO();
        dto.setRutPaciente("11111111-1");
        dto.setFecha(null);
        dto.setPesoKg(65.0);
        dto.setTallaCm(170.0);
        dto.setCinturaCm(75.0);
        dto.setPlanAlimenticio("Plan mantención");
        dto.setObservaciones("   ");
        dto.setNutricionista("Dra. Ana Silva");

        when(fichaClinicaRepository.save(any(FichaClinica.class))).thenAnswer(inv -> inv.getArgument(0));

        FichaClinicaResponseDTO creada = fichaClinicaService.crearFicha(dto);

        assertEquals(LocalDate.now(), creada.getFecha());
        assertEquals("Control registrado digitalmente", creada.getObservaciones());
    }

    @Test
    void actualizarFicha_cuandoExisteConFechaYObservaciones_debeActualizarTodo() {
        FichaClinicaRequestDTO dto = new FichaClinicaRequestDTO();
        dto.setFecha(LocalDate.of(2026, 12, 1));
        dto.setPesoKg(68.0);
        dto.setTallaCm(175.0);
        dto.setCinturaCm(80.0);
        dto.setPlanAlimenticio("Nuevo plan");
        dto.setObservaciones("Baja 2 kg");

        when(fichaClinicaRepository.findById(1L)).thenReturn(Optional.of(fichaBase));
        when(fichaClinicaRepository.save(any(FichaClinica.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<FichaClinicaResponseDTO> actualizada = fichaClinicaService.actualizarFicha(1L, dto);

        assertTrue(actualizada.isPresent());
        assertEquals(LocalDate.of(2026, 12, 1), actualizada.get().getFecha());
        assertEquals(68.0, actualizada.get().getPesoKg());
        assertEquals(22.2, actualizada.get().getImc());
        assertEquals("Baja 2 kg", actualizada.get().getObservaciones());
    }

    @Test
    void actualizarFicha_sinFechaNiObservaciones_mantieneValoresAnteriores() {
        FichaClinicaRequestDTO dto = new FichaClinicaRequestDTO();
        dto.setFecha(null);
        dto.setPesoKg(69.0);
        dto.setTallaCm(175.0);
        dto.setCinturaCm(81.0);
        dto.setPlanAlimenticio("Plan ajustado");
        dto.setObservaciones(null);

        when(fichaClinicaRepository.findById(1L)).thenReturn(Optional.of(fichaBase));
        when(fichaClinicaRepository.save(any(FichaClinica.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<FichaClinicaResponseDTO> actualizada = fichaClinicaService.actualizarFicha(1L, dto);

        assertTrue(actualizada.isPresent());
        assertEquals(LocalDate.of(2026, 11, 20), actualizada.get().getFecha());
        assertEquals("Buen progreso", actualizada.get().getObservaciones());
    }

    @Test
    void actualizarFicha_cuandoNoExiste_debeLanzarExcepcion() {
        when(fichaClinicaRepository.findById(77L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> fichaClinicaService.actualizarFicha(77L, new FichaClinicaRequestDTO()));
    }
}
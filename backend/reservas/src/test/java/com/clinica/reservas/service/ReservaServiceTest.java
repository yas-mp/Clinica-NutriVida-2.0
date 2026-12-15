package com.clinica.reservas.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.clinica.reservas.dto.ReservaRequestDTO;
import com.clinica.reservas.dto.ReservaResponseDTO;
import com.clinica.reservas.model.Reserva;
import com.clinica.reservas.repository.ReservaRepository;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;

    @InjectMocks
    private ReservaService reservaService;

    private Reserva reservaBase;

    @BeforeEach
    void setUp() {
        reservaBase = new Reserva();
        reservaBase.setId(1L);
        reservaBase.setRutPaciente("188663338");
        reservaBase.setServicio("Evaluación Nutricional");
        reservaBase.setProfesional("Dra. Camila Soto");
        reservaBase.setMotivo("Control mensual");
        reservaBase.setFecha(LocalDate.of(2026, 12, 1));
        reservaBase.setHora("10:00");
        reservaBase.setEstado("Pendiente");
        reservaBase.setRecordatorioEnviado(true);
        reservaBase.setFechaCreacion(LocalDateTime.now());
    }

    @Test
    void listarReservas_debeRetornarListaDTO() {
        when(reservaRepository.findAll()).thenReturn(List.of(reservaBase));

        List<ReservaResponseDTO> resultado = reservaService.listarReservas();

        assertEquals(1, resultado.size());
        assertEquals("188663338", resultado.get(0).getRutPaciente());
        verify(reservaRepository).findAll();
    }

    @Test
    void buscarPorId_cuandoExiste_debeRetornarDTO() {
        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reservaBase));

        Optional<ReservaResponseDTO> resultado = reservaService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Dra. Camila Soto", resultado.get().getProfesional());
    }

    @Test
    void buscarPorId_cuandoNoExiste_debeLanzarExcepcion() {
        when(reservaRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> reservaService.buscarPorId(99L));
        assertTrue(ex.getMessage().contains("99"));
    }

    @Test
    void listarPorPaciente_debeLimpiarRutYListar() {
        when(reservaRepository.findByRutPacienteOrderByFechaDescHoraDesc("188663338"))
                .thenReturn(List.of(reservaBase));

        List<ReservaResponseDTO> resultado = reservaService.listarPorPaciente("18.866.333-8");

        assertEquals(1, resultado.size());
        verify(reservaRepository).findByRutPacienteOrderByFechaDescHoraDesc("188663338");
    }

    @Test
    void listarPorPaciente_cuandoRutEsNulo_debeConsultarConCadenaVacia() {
        when(reservaRepository.findByRutPacienteOrderByFechaDescHoraDesc("")).thenReturn(List.of());

        List<ReservaResponseDTO> resultado = reservaService.listarPorPaciente(null);

        assertTrue(resultado.isEmpty());
        verify(reservaRepository).findByRutPacienteOrderByFechaDescHoraDesc("");
    }

    @Test
    void listarPorProfesional_debeRetornarAgenda() {
        when(reservaRepository.findByProfesionalOrderByFechaAscHoraAsc("Dra. Camila Soto"))
                .thenReturn(List.of(reservaBase));

        List<ReservaResponseDTO> resultado = reservaService.listarPorProfesional("Dra. Camila Soto");

        assertEquals(1, resultado.size());
        assertEquals("Evaluación Nutricional", resultado.get(0).getServicio());
    }

    @Test
    void crearReserva_cuandoHorarioDisponible_debeGuardarYRetornarDTO() {
        ReservaRequestDTO dto = new ReservaRequestDTO();
        dto.setRutPaciente("12.345.678-k");
        dto.setServicio("Nutrición Deportiva");
        dto.setProfesional("Dra. Camila Soto");
        dto.setMotivo("Primera consulta");
        dto.setFecha(LocalDate.of(2026, 12, 5));
        dto.setHora("11:30");

        when(reservaRepository.existsByProfesionalAndFechaAndHoraAndEstadoNot(
                "Dra. Camila Soto", dto.getFecha(), dto.getHora(), "Cancelada")).thenReturn(false);
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> {
            Reserva r = inv.getArgument(0);
            r.setId(10L);
            return r;
        });

        ReservaResponseDTO creada = reservaService.crearReserva(dto);

        assertEquals(10L, creada.getId());
        assertEquals("12345678K", creada.getRutPaciente());
        assertEquals("Pendiente", creada.getEstado());
        assertTrue(creada.getRecordatorioEnviado());
    }

    @Test
    void crearReserva_cuandoHorarioOcupado_debeLanzarExcepcion() {
        ReservaRequestDTO dto = new ReservaRequestDTO();
        dto.setRutPaciente("188663338");
        dto.setProfesional("Dra. Camila Soto");
        dto.setFecha(LocalDate.of(2026, 12, 1));
        dto.setHora("12:20");

        when(reservaRepository.existsByProfesionalAndFechaAndHoraAndEstadoNot(
                "Dra. Camila Soto", dto.getFecha(), dto.getHora(), "Cancelada")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> reservaService.crearReserva(dto));
        assertTrue(ex.getMessage().contains("ya tiene una cita reservada"));
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void reprogramarReserva_cuandoExisteYHorarioDisponible_debeActualizar() {
        ReservaRequestDTO dto = new ReservaRequestDTO();
        dto.setServicio("Plan Deportivo");
        dto.setProfesional("Dr. Luis Rojas");
        dto.setMotivo("Cambio de hora");
        dto.setFecha(LocalDate.of(2026, 12, 10));
        dto.setHora("12:20");

        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reservaBase));
        when(reservaRepository.existsByProfesionalAndFechaAndHoraAndEstadoNotAndIdNot(
                "Dr. Luis Rojas", dto.getFecha(), dto.getHora(), "Cancelada", 1L)).thenReturn(false);
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<ReservaResponseDTO> reprogramada = reservaService.reprogramarReserva(1L, dto);

        assertTrue(reprogramada.isPresent());
        assertEquals("Dr. Luis Rojas", reprogramada.get().getProfesional());
        assertEquals(LocalDate.of(2026, 12, 10), reprogramada.get().getFecha());
        assertEquals("Pendiente", reprogramada.get().getEstado());
    }

    @Test
    void reprogramarReserva_cuandoHorarioOcupado_debeLanzarExcepcion() {
        ReservaRequestDTO dto = new ReservaRequestDTO();
        dto.setProfesional("Dra. Camila Soto");
        dto.setFecha(LocalDate.of(2026, 12, 2));
        dto.setHora("12:20");

        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reservaBase));
        when(reservaRepository.existsByProfesionalAndFechaAndHoraAndEstadoNotAndIdNot(
                "Dra. Camila Soto", dto.getFecha(), dto.getHora(), "Cancelada", 1L)).thenReturn(true);

        assertThrows(RuntimeException.class, () -> reservaService.reprogramarReserva(1L, dto));
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void reprogramarReserva_cuandoNoExiste_debeLanzarExcepcion() {
        when(reservaRepository.findById(88L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> reservaService.reprogramarReserva(88L, new ReservaRequestDTO()));
    }

    @Test
    void cambiarEstado_cuandoExiste_debeActualizarEstado() {
        when(reservaRepository.findById(1L)).thenReturn(Optional.of(reservaBase));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        ReservaResponseDTO actualizada = reservaService.cambiarEstado(1L, "Confirmada");

        assertEquals("Confirmada", actualizada.getEstado());
    }

    @Test
    void cambiarEstado_cuandoNoExiste_debeLanzarExcepcion() {
        when(reservaRepository.findById(77L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> reservaService.cambiarEstado(77L, "Cancelada"));
    }
}
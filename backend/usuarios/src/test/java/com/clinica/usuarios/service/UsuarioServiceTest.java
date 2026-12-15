package com.clinica.usuarios.service;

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
import org.springframework.security.crypto.password.PasswordEncoder;

import com.clinica.usuarios.Dtos.UsuarioRequestDTO;
import com.clinica.usuarios.Dtos.UsuarioResponseDTO;
import com.clinica.usuarios.model.RolUsuario;
import com.clinica.usuarios.model.Usuario;
import com.clinica.usuarios.repository.RolUsuarioRepository;
import com.clinica.usuarios.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private RolUsuarioRepository rolUsuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private RolUsuario rolPaciente;
    private RolUsuario rolAdmin;
    private Usuario usuarioBase;

    @BeforeEach
    void setUp() {
        rolPaciente = new RolUsuario();
        rolPaciente.setId(1L);
        rolPaciente.setNombreRol("PACIENTE");

        rolAdmin = new RolUsuario();
        rolAdmin.setId(2L);
        rolAdmin.setNombreRol("ADMIN");

        usuarioBase = new Usuario();
        usuarioBase.setId(1L);
        usuarioBase.setRut("188663338");
        usuarioBase.setNombres("Juan");
        usuarioBase.setApellidos("Pérez");
        usuarioBase.setCorreo("juan@nutrivida.cl");
        usuarioBase.setPassword("$2a$10$hashedPassword");
        usuarioBase.setComuna("Providencia");
        usuarioBase.setRegion("Metropolitana");
        usuarioBase.setActivo(true);
        usuarioBase.setRol(rolPaciente);
    }

    @Test
    void listarUsuarios_debeRetornarListaDTO() {
        Usuario sinRol = new Usuario();
        sinRol.setId(2L);
        sinRol.setRut("123456789");
        sinRol.setNombres("Ana");
        sinRol.setApellidos("Gómez");
        sinRol.setCorreo("ana@test.cl");
        sinRol.setActivo(true);
        sinRol.setRol(null);

        when(usuarioRepository.findAll()).thenReturn(List.of(usuarioBase, sinRol));

        List<UsuarioResponseDTO> resultado = usuarioService.listarUsuarios();

        assertEquals(2, resultado.size());
        assertEquals("PACIENTE", resultado.get(0).getRol());
        assertNull(resultado.get(1).getRol());
    }

    @Test
    void buscarPorId_cuandoExiste_debeRetornarDTO() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioBase));

        Optional<UsuarioResponseDTO> resultado = usuarioService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("juan@nutrivida.cl", resultado.get().getCorreo());
    }

    @Test
    void buscarPorId_cuandoNoExiste_debeLanzarExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> usuarioService.buscarPorId(99L));
        assertTrue(ex.getMessage().contains("99"));
    }

    @Test
    void crearUsuario_sinRolId_debeAsignarRolPacientePorDefecto() {
        UsuarioRequestDTO dto = construirRequest(null);

        when(usuarioRepository.existsByCorreo(dto.getCorreo())).thenReturn(false);
        when(usuarioRepository.existsByRut(dto.getRut())).thenReturn(false);
        when(rolUsuarioRepository.findByNombreRol("PACIENTE")).thenReturn(Optional.of(rolPaciente));
        when(passwordEncoder.encode("123456")).thenReturn("encodedPass");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        UsuarioResponseDTO creado = usuarioService.crearUsuario(dto);

        assertEquals(10L, creado.getId());
        assertEquals("PACIENTE", creado.getRol());
        assertTrue(creado.getActivo());
        verify(passwordEncoder).encode("123456");
    }

    @Test
    void crearUsuario_conRolIdExplicito_debeAsignarRolSolicitado() {
        UsuarioRequestDTO dto = construirRequest(2L);

        when(usuarioRepository.existsByCorreo(dto.getCorreo())).thenReturn(false);
        when(usuarioRepository.existsByRut(dto.getRut())).thenReturn(false);
        when(rolUsuarioRepository.findById(2L)).thenReturn(Optional.of(rolAdmin));
        when(passwordEncoder.encode("123456")).thenReturn("encodedPass");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponseDTO creado = usuarioService.crearUsuario(dto);

        assertEquals("ADMIN", creado.getRol());
    }

    @Test
    void crearUsuario_cuandoCorreoDuplicado_debeLanzarExcepcion() {
        UsuarioRequestDTO dto = construirRequest(null);
        when(usuarioRepository.existsByCorreo(dto.getCorreo())).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> usuarioService.crearUsuario(dto));
        assertTrue(ex.getMessage().contains("correo ya está registrado"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void crearUsuario_cuandoRutDuplicado_debeLanzarExcepcion() {
        UsuarioRequestDTO dto = construirRequest(null);
        when(usuarioRepository.existsByCorreo(dto.getCorreo())).thenReturn(false);
        when(usuarioRepository.existsByRut(dto.getRut())).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> usuarioService.crearUsuario(dto));
        assertTrue(ex.getMessage().contains("RUT ya se encuentra registrado"));
    }

    @Test
    void crearUsuario_cuandoRolNoExiste_debeLanzarExcepcion() {
        UsuarioRequestDTO dto = construirRequest(99L);
        when(usuarioRepository.existsByCorreo(dto.getCorreo())).thenReturn(false);
        when(usuarioRepository.existsByRut(dto.getRut())).thenReturn(false);
        when(rolUsuarioRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> usuarioService.crearUsuario(dto));
        assertTrue(ex.getMessage().contains("Rol no encontrado"));
    }

    @Test
    void actualizarUsuario_conYsinRolId_debeActualizar() {
        UsuarioRequestDTO dtoSinRol = construirRequest(null);
        dtoSinRol.setNombres("Carlos");

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioBase));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<UsuarioResponseDTO> actualizado1 = usuarioService.actualizarUsuario(1L, dtoSinRol);
        assertTrue(actualizado1.isPresent());
        assertEquals("Carlos", actualizado1.get().getNombres());
        assertEquals("PACIENTE", actualizado1.get().getRol());

        UsuarioRequestDTO dtoConRol = construirRequest(2L);
        when(rolUsuarioRepository.findById(2L)).thenReturn(Optional.of(rolAdmin));

        Optional<UsuarioResponseDTO> actualizado2 = usuarioService.actualizarUsuario(1L, dtoConRol);
        assertEquals("ADMIN", actualizado2.get().getRol());
    }

    @Test
    void actualizarUsuario_cuandoNoExiste_debeLanzarExcepcion() {
        when(usuarioRepository.findById(88L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> usuarioService.actualizarUsuario(88L, construirRequest(null)));
    }

    @Test
    void cambiarEstado_debeActualizarActivo() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioBase));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponseDTO desactivado = usuarioService.cambiarEstado(1L, false);

        assertFalse(desactivado.getActivo());
    }

    @Test
    void login_cuandoCredencialesValidasYActivo_debeRetornarDTO() {
        when(usuarioRepository.findByCorreo("juan@nutrivida.cl")).thenReturn(Optional.of(usuarioBase));
        when(passwordEncoder.matches("123456", "$2a$10$hashedPassword")).thenReturn(true);

        UsuarioResponseDTO resultado = usuarioService.login("juan@nutrivida.cl", "123456");

        assertEquals(1L, resultado.getId());
        assertEquals("juan@nutrivida.cl", resultado.getCorreo());
    }

    @Test
    void login_cuandoUsuarioNoExiste_debeLanzarExcepcion() {
        when(usuarioRepository.findByCorreo("no@existe.cl")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> usuarioService.login("no@existe.cl", "123456"));
        assertTrue(ex.getMessage().contains("Correo o contraseña incorrectos"));
    }

    @Test
    void login_cuandoUsuarioDesactivado_debeLanzarExcepcion() {
        usuarioBase.setActivo(false);
        when(usuarioRepository.findByCorreo("juan@nutrivida.cl")).thenReturn(Optional.of(usuarioBase));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> usuarioService.login("juan@nutrivida.cl", "123456"));
        assertTrue(ex.getMessage().contains("desactivado"));
    }

    @Test
    void login_cuandoPasswordIncorrecta_debeLanzarExcepcion() {
        when(usuarioRepository.findByCorreo("juan@nutrivida.cl")).thenReturn(Optional.of(usuarioBase));
        when(passwordEncoder.matches("wrong", "$2a$10$hashedPassword")).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> usuarioService.login("juan@nutrivida.cl", "wrong"));
        assertTrue(ex.getMessage().contains("Correo o contraseña incorrectos"));
    }

    @Test
    void cambiarRol_cuandoExistenUsuarioYRol_debeActualizar() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioBase));
        when(rolUsuarioRepository.findById(2L)).thenReturn(Optional.of(rolAdmin));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponseDTO actualizado = usuarioService.cambiarRol(1L, 2L);

        assertEquals("ADMIN", actualizado.getRol());
    }

    @Test
    void eliminarUsuario_cuandoExiste_debeEliminar() {
        when(usuarioRepository.existsById(1L)).thenReturn(true);

        usuarioService.eliminarUsuario(1L);

        verify(usuarioRepository).deleteById(1L);
    }

    @Test
    void eliminarUsuario_cuandoNoExiste_debeLanzarExcepcion() {
        when(usuarioRepository.existsById(77L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> usuarioService.eliminarUsuario(77L));
        verify(usuarioRepository, never()).deleteById(any());
    }

    private UsuarioRequestDTO construirRequest(Long rolId) {
        UsuarioRequestDTO dto = new UsuarioRequestDTO();
        dto.setRut("123456789");
        dto.setNombres("Pedro");
        dto.setApellidos("Soto");
        dto.setCorreo("pedro@nutrivida.cl");
        dto.setPassword("123456");
        dto.setComuna("Santiago");
        dto.setRegion("Metropolitana");
        dto.setRolId(rolId);
        return dto;
    }
}
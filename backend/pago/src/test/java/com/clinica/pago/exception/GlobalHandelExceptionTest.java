package com.clinica.pago.exception;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.servlet.http.HttpServletRequest;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/pagos");
    }

    @Test
    void handleValidationErrors_debeRetornar400YDetalles() {
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("pagoRequestDTO", "monto", "El monto es obligatorio");
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ErrorResponseDTO> response = handler.handleValidationErrors(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Bad Request", response.getBody().getError());
        assertEquals("Error de validación en los datos enviados", response.getBody().getMensaje());
        assertEquals("/api/pagos", response.getBody().getPath());
        assertEquals(1, response.getBody().getDetalles().size());
        assertTrue(response.getBody().getDetalles().get(0).contains("monto: El monto es obligatorio"));
        assertNotNull(response.getBody().getTimestamp());
    }

    @Test
    void handleRuntimeException_debeRetornar400ConMensaje() {
        RuntimeException ex = new RuntimeException("Pago no encontrado con ID: 99");

        ResponseEntity<ErrorResponseDTO> response = handler.handleRuntimeException(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Pago no encontrado con ID: 99", response.getBody().getMensaje());
        assertEquals(List.of("Pago no encontrado con ID: 99"), response.getBody().getDetalles());
    }

    @Test
    void handleGeneralException_debeRetornar500() {
        Exception ex = new Exception("Fallo de conexión");

        ResponseEntity<ErrorResponseDTO> response = handler.handleGeneralException(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertEquals("Internal Server Error", response.getBody().getError());
        assertEquals("Ocurrió un error inesperado en el servidor", response.getBody().getMensaje());
        assertEquals(List.of("Fallo de conexión"), response.getBody().getDetalles());
    }

    @Test
    void testErrorResponseDTOSetters() {
        LocalDateTime ahora = LocalDateTime.now();
        ErrorResponseDTO dto = new ErrorResponseDTO();
        dto.setTimestamp(ahora);
        dto.setStatus(404);
        dto.setError("Not Found");
        dto.setMensaje("No existe");
        dto.setPath("/api/test");
        dto.setDetalles(List.of("Detalle 1"));

        assertEquals(ahora, dto.getTimestamp());
        assertEquals(404, dto.getStatus());
        assertEquals("Not Found", dto.getError());
        assertEquals("No existe", dto.getMensaje());
        assertEquals("/api/test", dto.getPath());
        assertEquals(List.of("Detalle 1"), dto.getDetalles());
    }
}
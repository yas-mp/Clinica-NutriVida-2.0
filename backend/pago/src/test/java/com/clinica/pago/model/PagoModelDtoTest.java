package com.clinica.pago.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.clinica.pago.dto.PagoRequestDTO;
import com.clinica.pago.dto.PagoResponseDTO;

class PagoModelDtoTest {

    @Test
    void testEntidadYDTOs() {
        LocalDate hoy = LocalDate.now();
        LocalDateTime ahora = LocalDateTime.now();

        Pago p = new Pago();
        p.setId(1L);
        p.setNumeroComprobante("PAY-1");
        p.setUsuarioId(2L);
        p.setRutPaciente("188663338");
        p.setTitular("Juan");
        p.setCorreo("juan@test.cl");
        p.setIdReserva("R1");
        p.setIdServicio(3L);
        p.setCodigoServicio("NUT");
        p.setServicioNombre("Consulta");
        p.setMetodoPago("Debito");
        p.setUltimos4Digitos("1234");
        p.setMonto(30000);
        p.setEstado("Aprobado");
        p.setObservacion("Obs");
        p.setFechaPago(hoy);
        p.setFechaCreacion(ahora);

        assertEquals(1L, p.getId());
        assertEquals("PAY-1", p.getNumeroComprobante());
        assertEquals(2L, p.getUsuarioId());
        assertEquals("188663338", p.getRutPaciente());
        assertEquals("Juan", p.getTitular());
        assertEquals("juan@test.cl", p.getCorreo());
        assertEquals("R1", p.getIdReserva());
        assertEquals(3L, p.getIdServicio());
        assertEquals("NUT", p.getCodigoServicio());
        assertEquals("Consulta", p.getServicioNombre());
        assertEquals("Debito", p.getMetodoPago());
        assertEquals("1234", p.getUltimos4Digitos());
        assertEquals(30000, p.getMonto());
        assertEquals("Aprobado", p.getEstado());
        assertEquals("Obs", p.getObservacion());
        assertEquals(hoy, p.getFechaPago());
        assertEquals(ahora, p.getFechaCreacion());

        PagoRequestDTO req = new PagoRequestDTO();
        req.setNumeroComprobante("PAY-1");
        req.setUsuarioId(2L);
        req.setRutPaciente("188663338");
        req.setTitular("Juan");
        req.setCorreo("juan@test.cl");
        req.setIdReserva("R1");
        req.setIdServicio(3L);
        req.setCodigoServicio("NUT");
        req.setServicioNombre("Consulta");
        req.setMetodoPago("Debito");
        req.setUltimos4Digitos("1234");
        req.setMonto(30000);
        req.setEstado("Aprobado");
        req.setObservacion("Obs");
        req.setFechaPago(hoy);

        assertEquals("PAY-1", req.getNumeroComprobante());
        assertEquals(2L, req.getUsuarioId());
        assertEquals("188663338", req.getRutPaciente());
        assertEquals("Juan", req.getTitular());
        assertEquals("juan@test.cl", req.getCorreo());
        assertEquals("R1", req.getIdReserva());
        assertEquals(3L, req.getIdServicio());
        assertEquals("NUT", req.getCodigoServicio());
        assertEquals("Consulta", req.getServicioNombre());
        assertEquals("Debito", req.getMetodoPago());
        assertEquals("1234", req.getUltimos4Digitos());
        assertEquals(30000, req.getMonto());
        assertEquals("Aprobado", req.getEstado());
        assertEquals("Obs", req.getObservacion());
        assertEquals(hoy, req.getFechaPago());

        PagoResponseDTO res = new PagoResponseDTO(
            1L, "PAY-1", 2L, "188663338", "Juan", "juan@test.cl",
            "R1", 3L, "NUT", "Consulta", "Debito", "1234",
            30000, "Aprobado", "Obs", hoy, ahora
        );
        assertEquals(1L, res.getId());
        assertEquals("PAY-1", res.getNumeroComprobante());
        assertEquals(2L, res.getUsuarioId());
        assertEquals("188663338", res.getRutPaciente());
        assertEquals("Juan", res.getTitular());
        assertEquals("juan@test.cl", res.getCorreo());
        assertEquals("R1", res.getIdReserva());
        assertEquals(3L, res.getIdServicio());
        assertEquals("NUT", res.getCodigoServicio());
        assertEquals("Consulta", res.getServicioNombre());
        assertEquals("Debito", res.getMetodoPago());
        assertEquals("1234", res.getUltimos4Digitos());
        assertEquals(30000, res.getMonto());
        assertEquals("Aprobado", res.getEstado());
        assertEquals("Obs", res.getObservacion());
        assertEquals(hoy, res.getFechaPago());
        assertEquals(ahora, res.getFechaCreacion());
    }
}
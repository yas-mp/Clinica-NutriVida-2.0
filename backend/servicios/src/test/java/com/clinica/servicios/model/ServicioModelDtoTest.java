package com.clinica.servicios.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.clinica.servicios.Dtos.ServicioRequestDTO;
import com.clinica.servicios.Dtos.ServicioResponseDTO;
import com.clinica.servicios.Dtos.TipoServicioRequestDTO;
import com.clinica.servicios.Dtos.TipoServicioResponseDTO;

class ServicioModelDtoTest {

    @Test
    void testEntidadesYDTOs() {
        TipoServicio tipo = new TipoServicio();
        tipo.setId(1L);
        tipo.setNombreTipo("Evaluación");
        tipo.setDescripcion("Desc tipo");

        assertEquals(1L, tipo.getId());
        assertEquals("Evaluación", tipo.getNombreTipo());
        assertEquals("Desc tipo", tipo.getDescripcion());

        Servicio s = new Servicio();
        s.setId(1L);
        s.setCodigo("NUT-01");
        s.setNombre("Consulta");
        s.setDuracion("45 min");
        s.setModalidad("Presencial");
        s.setProfesional("Dra. Camila");
        s.setPrecio(30000);
        s.setDescripcion("Desc");
        s.setImagen("img.jpg");
        s.setTipo(tipo);

        assertEquals(1L, s.getId());
        assertEquals("NUT-01", s.getCodigo());
        assertEquals("Consulta", s.getNombre());
        assertEquals("45 min", s.getDuracion());
        assertEquals("Presencial", s.getModalidad());
        assertEquals("Dra. Camila", s.getProfesional());
        assertEquals(30000, s.getPrecio());
        assertEquals("Desc", s.getDescripcion());
        assertEquals("img.jpg", s.getImagen());
        assertEquals(tipo, s.getTipo());

        ServicioRequestDTO req = new ServicioRequestDTO();
        req.setCodigo("NUT-01");
        req.setNombre("Consulta");
        req.setDuracion("45 min");
        req.setModalidad("Presencial");
        req.setProfesional("Dra. Camila");
        req.setPrecio(30000);
        req.setDescripcion("Desc");
        req.setImagen("img.jpg");
        req.setTipoId(1L);

        assertEquals("NUT-01", req.getCodigo());
        assertEquals("Consulta", req.getNombre());
        assertEquals("45 min", req.getDuracion());
        assertEquals("Presencial", req.getModalidad());
        assertEquals("Dra. Camila", req.getProfesional());
        assertEquals(30000, req.getPrecio());
        assertEquals("Desc", req.getDescripcion());
        assertEquals("img.jpg", req.getImagen());
        assertEquals(1L, req.getTipoId());

        ServicioResponseDTO res = new ServicioResponseDTO(
            1L, "NUT-01", "Consulta", "Evaluación", 1L,
            "45 min", "Presencial", "Dra. Camila", 30000, "Desc", "img.jpg"
        );
        assertEquals(1L, res.getId());
        assertEquals("NUT-01", res.getCodigo());
        assertEquals("Consulta", res.getNombre());
        assertEquals("Evaluación", res.getTipo());
        assertEquals(1L, res.getTipoId());
        assertEquals("45 min", res.getDuracion());
        assertEquals("Presencial", res.getModalidad());
        assertEquals("Dra. Camila", res.getProfesional());
        assertEquals(30000, res.getPrecio());
        assertEquals("Desc", res.getDescripcion());
        assertEquals("img.jpg", res.getImagen());

        TipoServicioRequestDTO tipoReq = new TipoServicioRequestDTO();
        tipoReq.setNombreTipo("Evaluación");
        tipoReq.setDescripcion("Desc tipo");
        assertEquals("Evaluación", tipoReq.getNombreTipo());
        assertEquals("Desc tipo", tipoReq.getDescripcion());

        TipoServicioResponseDTO tipoRes = new TipoServicioResponseDTO(1L, "Evaluación", "Desc tipo");
        assertEquals(1L, tipoRes.getId());
        assertEquals("Evaluación", tipoRes.getNombreTipo());
        assertEquals("Desc tipo", tipoRes.getDescripcion());
    }
}
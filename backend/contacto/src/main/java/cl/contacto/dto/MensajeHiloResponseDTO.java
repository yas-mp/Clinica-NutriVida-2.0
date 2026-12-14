package cl.contacto.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Mensaje individual del hilo de conversación de un ticket de contacto")
public class MensajeHiloResponseDTO {

    @Schema(
        description = "Identificador único del mensaje del hilo",
        example = "1")
    private Long id;

    @Schema(
        description = "Identificador del ticket de contacto al que pertenece el mensaje",
        example = "1")
    private Long contactoId;

    @Schema(
        description = "Rol de quien escribió el mensaje",
        example = "PACIENTE")
    private String emisorRol;

    @Schema(
        description = "Nombre visible de quien escribió el mensaje",
        example = "Carlos Andrés Muñoz")
    private String emisorNombre;

    @Schema(
        description = "Contenido del mensaje",
        example = "Gracias, necesito confirmar el valor de la consulta online.")
    private String contenido;

    @Schema(
        description = "Indica si el mensaje ya fue leído por el destinatario",
        example = "false")
    private Boolean leido;

    @Schema(
        description = "Fecha y hora en que el mensaje fue enviado",
        example = "2026-11-16T10:30:00")
    private LocalDateTime fechaEnvio;
}

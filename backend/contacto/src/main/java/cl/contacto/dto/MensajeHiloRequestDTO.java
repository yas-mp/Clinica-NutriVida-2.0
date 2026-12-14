package cl.contacto.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos de entrada para agregar una nueva réplica al hilo de un mensaje de contacto")
public class MensajeHiloRequestDTO {

    @NotBlank(message = "El rol del emisor es obligatorio")
    @Size(max = 30, message = "El rol del emisor no puede superar los 30 caracteres")
    @Schema(
        description = "Rol de quien escribe: USUARIO, PACIENTE, NUTRICIONISTA o ADMINISTRADOR",
        example = "PACIENTE",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private String emisorRol;

    @NotBlank(message = "El nombre del emisor es obligatorio")
    @Size(max = 100, message = "El nombre del emisor no puede superar los 100 caracteres")
    @Schema(
        description = "Nombre visible de quien escribe el mensaje",
        example = "Carlos Andrés Muñoz",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private String emisorNombre;

    @NotBlank(message = "El contenido del mensaje es obligatorio")
    @Size(max = 1000, message = "El contenido no puede superar los 1000 caracteres")
    @Schema(
        description = "Contenido de la nueva réplica",
        example = "Gracias, necesito confirmar el valor de la consulta online.",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private String contenido;
}

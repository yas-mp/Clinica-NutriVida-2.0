package cl.contacto.model;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "contacto_mensaje_hilo")
@Schema(description = "Mensaje individual perteneciente al hilo de conversación de un ticket de contacto")
public class MensajeHilo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Schema(
        description = "Identificador único del mensaje del hilo",
        example = "1",
        accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Column(name = "contacto_id", nullable = false)
    @Schema(
        description = "Identificador del ticket de contacto al que pertenece el mensaje",
        example = "1",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private Long contactoId;

    @Column(name = "emisor_rol", nullable = false, length = 30)
    @Schema(
        description = "Rol de quien escribió el mensaje (USUARIO, PACIENTE, NUTRICIONISTA o ADMINISTRADOR)",
        example = "PACIENTE",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private String emisorRol;

    @Column(name = "emisor_nombre", nullable = false, length = 100)
    @Schema(
        description = "Nombre visible de quien escribió el mensaje",
        example = "Carlos Andrés Muñoz",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private String emisorNombre;

    @Column(name = "contenido", nullable = false, length = 1000)
    @Schema(
        description = "Contenido del mensaje",
        example = "Gracias, necesito confirmar el valor de la consulta online.",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private String contenido;

    @Column(name = "leido", nullable = false)
    @Schema(
        description = "Indica si el mensaje ya fue leído por el destinatario",
        example = "false")
    private Boolean leido = false;

    @Column(name = "fecha_envio", nullable = false)
    @Schema(
        description = "Fecha y hora en que el mensaje fue enviado",
        example = "2026-11-16T10:30:00",
        accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime fechaEnvio;

    @PrePersist
    protected void onCreate() {
        if (this.fechaEnvio == null) {
            this.fechaEnvio = LocalDateTime.now();
        }
        if (this.leido == null) {
            this.leido = false;
        }
    }
}

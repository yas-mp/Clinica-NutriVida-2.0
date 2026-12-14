import React, { useState } from "react";
import Boton from "../atomos/Boton";
import type { ContactoMensaje, MensajeHilo } from "../../services/contactoService";

interface TablaContactosAdminProps {
  listaContactos: ContactoMensaje[];
  onMarcarLeido: (id: number, leido: boolean) => void;
  onResponder: (contacto: ContactoMensaje) => void;
  onEliminar: (id: number) => void;
}

function formatearFecha(fecha: string | null): string {
  if (!fecha) {
    return "—";
  }

  const parseada = new Date(fecha);
  if (Number.isNaN(parseada.getTime())) {
    return fecha;
  }

  return new Intl.DateTimeFormat("es-CL", {
    dateStyle: "short",
    timeStyle: "short",
  }).format(parseada);
}

function claseEstado(estado: string): string {
  switch (estado) {
    case "Pendiente":
      return "badge bg-warning text-dark";
    case "Leído":
      return "badge bg-info text-dark";
    case "Respondido":
      return "badge bg-success";
    default:
      return "badge bg-secondary";
  }
}

function etiquetaRol(rol: string): string {
  switch (rol.toUpperCase()) {
    case "ADMINISTRADOR":
      return "Administrador";
    case "PACIENTE":
      return "Paciente";
    case "NUTRICIONISTA":
      return "Nutricionista";
    default:
      return "Usuario";
  }
}

function construirHilo(contacto: ContactoMensaje): MensajeHilo[] {
  const hilo = Array.isArray(contacto.hilo) ? [...contacto.hilo] : [];

  if (hilo.length === 0) {
    hilo.push({
      id: -contacto.id,
      contactoId: contacto.id,
      emisorRol: "USUARIO",
      emisorNombre: contacto.nombre,
      contenido: contacto.mensaje,
      leido: contacto.leido,
      fechaEnvio: contacto.fechaEnvio,
    });

    if (contacto.respuesta) {
      hilo.push({
        id: -contacto.id - 1,
        contactoId: contacto.id,
        emisorRol: "ADMINISTRADOR",
        emisorNombre: "Administrador NutriVida",
        contenido: contacto.respuesta,
        leido: true,
        fechaEnvio: contacto.fechaRespuesta ?? contacto.fechaEnvio,
      });
    }
  }

  return hilo.sort(
    (a, b) => new Date(a.fechaEnvio).getTime() - new Date(b.fechaEnvio).getTime(),
  );
}

export const TablaContactosAdmin: React.FC<TablaContactosAdminProps> = ({
  listaContactos,
  onMarcarLeido,
  onResponder,
  onEliminar,
}) => {
  const [hiloAbiertoId, setHiloAbiertoId] = useState<number | null>(null);

  return (
    <div className="table-responsive">
      <table className="table table-hover align-middle">
        <thead className="table-dark">
          <tr>
            <th>Fecha</th>
            <th>Nombre</th>
            <th>Correo</th>
            <th>Asunto</th>
            <th>Mensaje</th>
            <th>Estado</th>
            <th>Leído</th>
            <th>Acción</th>
          </tr>
        </thead>
        <tbody>
          {listaContactos.length === 0 ? (
            <tr>
              <td colSpan={8} className="text-center py-3">
                No hay mensajes de contacto registrados.
              </td>
            </tr>
          ) : (
            listaContactos.map((contacto) => {
              const hilo = construirHilo(contacto);
              const hiloAbierto = hiloAbiertoId === contacto.id;

              return (
                <React.Fragment key={contacto.id}>
                  <tr>
                    <td className="text-nowrap">{formatearFecha(contacto.fechaEnvio)}</td>
                    <td>
                      <strong>{contacto.nombre}</strong>
                      {contacto.telefono && (
                        <div className="small text-muted">{contacto.telefono}</div>
                      )}
                    </td>
                    <td>{contacto.correo}</td>
                    <td>{contacto.asunto || "Consulta general"}</td>
                    <td style={{ minWidth: "220px" }}>
                      <span className="d-inline-block text-truncate" style={{ maxWidth: "260px" }}>
                        {contacto.mensaje}
                      </span>
                      {contacto.respuesta && (
                        <div className="small text-success mt-1">
                          <strong>Última respuesta:</strong>{" "}
                          <span className="d-inline-block text-truncate" style={{ maxWidth: "240px" }}>
                            {contacto.respuesta}
                          </span>
                        </div>
                      )}
                      <div className="small text-muted mt-1">
                        {hilo.length} {hilo.length === 1 ? "mensaje en el hilo" : "mensajes en el hilo"}
                      </div>
                    </td>
                    <td>
                      <span className={claseEstado(contacto.estado)}>
                        {contacto.estado || "Pendiente"}
                      </span>
                    </td>
                    <td>{contacto.leido ? "Sí" : "No"}</td>
                    <td style={{ minWidth: "240px" }}>
                      <div className="d-flex flex-wrap gap-1">
                        <Boton
                          label={contacto.leido ? "Marcar no leído" : "Marcar leído"}
                          className="btn btn-outline-success btn-sm"
                          onClick={() => onMarcarLeido(contacto.id, !contacto.leido)}
                        />
                        <Boton
                          label={hiloAbierto ? "Ocultar hilo" : "Ver hilo"}
                          className="btn btn-outline-primary btn-sm"
                          onClick={() =>
                            setHiloAbiertoId((actual) =>
                              actual === contacto.id ? null : contacto.id,
                            )
                          }
                        />
                        <Boton
                          label="Responder"
                          className="btn btn-warning btn-sm"
                          onClick={() => onResponder(contacto)}
                        />
                        <Boton
                          label="Eliminar"
                          className="btn btn-danger btn-sm"
                          onClick={() => onEliminar(contacto.id)}
                        />
                      </div>
                    </td>
                  </tr>

                  {hiloAbierto && (
                    <tr>
                      <td colSpan={8} className="bg-light">
                        <div className="p-2">
                          <h6 className="fw-bold mb-2">
                            Hilo completo de la conversación con {contacto.nombre}
                          </h6>
                          <div
                            className="d-flex flex-column gap-2"
                            style={{ maxHeight: "360px", overflowY: "auto" }}
                          >
                            {hilo.map((mensaje) => {
                              const esAdmin =
                                mensaje.emisorRol.toUpperCase() === "ADMINISTRADOR";

                              return (
                                <div
                                  key={mensaje.id}
                                  className={`p-2 rounded border ${esAdmin ? "bg-white border-success-subtle" : "bg-white border-secondary-subtle"}`}
                                >
                                  <div className="d-flex justify-content-between flex-wrap gap-2 small">
                                    <span className="fw-bold">
                                      {mensaje.emisorNombre} · {etiquetaRol(mensaje.emisorRol)}
                                    </span>
                                    <span className="text-muted">
                                      {formatearFecha(mensaje.fechaEnvio)}
                                    </span>
                                  </div>
                                  <div
                                    className="mt-1"
                                    style={{ whiteSpace: "pre-wrap" }}
                                  >
                                    {mensaje.contenido}
                                  </div>
                                </div>
                              );
                            })}
                          </div>
                        </div>
                      </td>
                    </tr>
                  )}
                </React.Fragment>
              );
            })
          )}
        </tbody>
      </table>
    </div>
  );
};

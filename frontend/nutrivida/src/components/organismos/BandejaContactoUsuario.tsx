import React, { useCallback, useEffect, useMemo, useState } from "react";
import {
  agregarMensajeHilo,
  listarMensajesPorCorreo,
  obtenerMensajeError,
} from "../../services/contactoService";
import type { ContactoMensaje, MensajeHilo } from "../../services/contactoService";
import { obtenerSesionContacto } from "../../utils/sesionUsuario";

function formatearFecha(fecha: string | null | undefined): string {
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

function esAdministrador(mensaje: MensajeHilo): boolean {
  return mensaje.emisorRol.toUpperCase() === "ADMINISTRADOR";
}

/**
 * Construye el hilo visible de una consulta. Si el backend no entrega hilo
 * (por ejemplo, datos antiguos), cae al mensaje inicial y a la respuesta.
 */
function construirHilo(consulta: ContactoMensaje): MensajeHilo[] {
  const hilo = Array.isArray(consulta.hilo) ? [...consulta.hilo] : [];

  if (hilo.length === 0) {
    hilo.push({
      id: -consulta.id,
      contactoId: consulta.id,
      emisorRol: "USUARIO",
      emisorNombre: consulta.nombre,
      contenido: consulta.mensaje,
      leido: consulta.leido,
      fechaEnvio: consulta.fechaEnvio,
    });

    if (consulta.respuesta) {
      hilo.push({
        id: -consulta.id - 1,
        contactoId: consulta.id,
        emisorRol: "ADMINISTRADOR",
        emisorNombre: "Administrador NutriVida",
        contenido: consulta.respuesta,
        leido: true,
        fechaEnvio: consulta.fechaRespuesta ?? consulta.fechaEnvio,
      });
    }
  }

  return hilo.sort(
    (a, b) => new Date(a.fechaEnvio).getTime() - new Date(b.fechaEnvio).getTime(),
  );
}

export const BandejaContactoUsuario: React.FC = () => {
  const sesion = useMemo(() => obtenerSesionContacto(), []);

  const [consultas, setConsultas] = useState<ContactoMensaje[]>([]);
  const [cargando, setCargando] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [exito, setExito] = useState<string | null>(null);
  const [abiertaId, setAbiertaId] = useState<number | null>(null);
  const [respuesta, setRespuesta] = useState("");
  const [enviandoId, setEnviandoId] = useState<number | null>(null);

  const cargarConsultas = useCallback(async () => {
    if (!sesion) {
      return;
    }

    setCargando(true);
    setError(null);

    try {
      const datos = await listarMensajesPorCorreo(sesion.correo);
      setConsultas(datos);
      setAbiertaId((actual) => actual ?? datos[0]?.id ?? null);
    } catch (err) {
      setConsultas([]);
      setError(obtenerMensajeError(err));
    } finally {
      setCargando(false);
    }
  }, [sesion]);

  useEffect(() => {
    void cargarConsultas();
  }, [cargarConsultas]);

  useEffect(() => {
    const alEnviarConsulta = () => {
      void cargarConsultas();
    };

    window.addEventListener("nutrivida:contacto-enviado", alEnviarConsulta);
    return () => {
      window.removeEventListener("nutrivida:contacto-enviado", alEnviarConsulta);
    };
  }, [cargarConsultas]);

  if (!sesion) {
    return null;
  }

  const alternarConsulta = (id: number) => {
    setAbiertaId((actual) => (actual === id ? null : id));
    setRespuesta("");
    setError(null);
    setExito(null);
  };

  const enviarRespuesta = async (consulta: ContactoMensaje) => {
    const contenido = respuesta.trim();

    if (!contenido) {
      setError("Escribe una respuesta antes de enviarla.");
      return;
    }

    setEnviandoId(consulta.id);
    setError(null);
    setExito(null);

    try {
      const actualizada = await agregarMensajeHilo(consulta.id, {
        emisorRol: sesion.rol,
        emisorNombre: sesion.nombre,
        contenido,
      });

      setConsultas((lista) =>
        lista.map((item) => (item.id === actualizada.id ? actualizada : item)),
      );
      setAbiertaId(actualizada.id);
      setRespuesta("");
      setExito("Tu respuesta fue enviada. El administrador la revisará a la brevedad.");
    } catch (err) {
      setError(obtenerMensajeError(err));
    } finally {
      setEnviandoId(null);
    }
  };

  return (
    <section
      className="card border-0 shadow-lg mx-auto p-3 p-md-4"
      style={{ maxWidth: "900px", borderRadius: "16px" }}
      aria-labelledby="titulo-mis-consultas"
    >
      <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
        <div>
          <h3
            id="titulo-mis-consultas"
            className="fw-bold mb-1"
            style={{ color: "#2e7d32" }}
          >
            Mis Consultas y Respuestas
          </h3>
          <p className="text-muted small mb-0">
            Conversaciones asociadas a <strong>{sesion.correo}</strong>
          </p>
        </div>
        <button
          type="button"
          className="btn btn-outline-success btn-sm"
          onClick={() => void cargarConsultas()}
          disabled={cargando}
        >
          {cargando ? "Actualizando..." : "Actualizar"}
        </button>
      </div>

      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}

      {exito && (
        <div className="alert alert-success" role="status">
          {exito}
        </div>
      )}

      {cargando ? (
        <div className="text-center py-4" role="status" aria-live="polite">
          <div className="spinner-border text-success" aria-hidden="true"></div>
          <p className="text-muted mt-3 mb-0">Cargando tus consultas...</p>
        </div>
      ) : consultas.length === 0 ? (
        <div className="alert alert-light border mb-0" role="status">
          Aún no registras consultas con este correo. Usa el formulario para enviar
          tu primera consulta.
        </div>
      ) : (
        consultas.map((consulta) => {
          const abierta = abiertaId === consulta.id;
          const hilo = construirHilo(consulta);
          const enviando = enviandoId === consulta.id;

          return (
            <article key={consulta.id} className="border rounded-3 mb-3 overflow-hidden">
              <button
                type="button"
                className="btn btn-link text-decoration-none text-start text-dark w-100 p-3 d-flex justify-content-between align-items-center flex-wrap gap-2"
                onClick={() => alternarConsulta(consulta.id)}
                aria-expanded={abierta}
              >
                <span>
                  <span className="fw-bold d-block">
                    {consulta.asunto || "Consulta general"}
                  </span>
                  <span className="small text-muted d-block">
                    {formatearFecha(consulta.fechaEnvio)} · {hilo.length}{" "}
                    {hilo.length === 1 ? "mensaje" : "mensajes"}
                  </span>
                </span>
                <span className="d-flex align-items-center gap-2">
                  <span className={claseEstado(consulta.estado)}>
                    {consulta.estado || "Pendiente"}
                  </span>
                  <span className="badge bg-light text-dark border">
                    {abierta ? "Ocultar" : "Ver conversación"}
                  </span>
                </span>
              </button>

              {abierta && (
                <div className="px-3 pb-3">
                  <div
                    className="bg-light rounded p-3 mb-3"
                    style={{ maxHeight: "420px", overflowY: "auto" }}
                  >
                    {hilo.map((mensaje) => {
                      const admin = esAdministrador(mensaje);

                      return (
                        <div
                          key={mensaje.id}
                          className={`d-flex mb-2 ${admin ? "justify-content-end" : "justify-content-start"}`}
                        >
                          <div
                            className={`p-2 rounded-3 border ${admin ? "bg-success-subtle border-success-subtle" : "bg-white"}`}
                            style={{ maxWidth: "85%" }}
                          >
                            <div className="small fw-bold mb-1">
                              {mensaje.emisorNombre} · {etiquetaRol(mensaje.emisorRol)}
                            </div>
                            <div style={{ whiteSpace: "pre-wrap" }}>{mensaje.contenido}</div>
                            <div className="small text-muted text-end mt-1">
                              {formatearFecha(mensaje.fechaEnvio)}
                            </div>
                          </div>
                        </div>
                      );
                    })}
                  </div>

                  <label
                    htmlFor={`respuesta-contacto-${consulta.id}`}
                    className="form-label fw-bold"
                  >
                    Responder al administrador
                  </label>
                  <textarea
                    id={`respuesta-contacto-${consulta.id}`}
                    className="form-control"
                    rows={3}
                    maxLength={1000}
                    placeholder="Escribe tu respuesta..."
                    value={respuesta}
                    onChange={(event) => setRespuesta(event.target.value)}
                    style={{ resize: "vertical" }}
                  />
                  <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 mt-2">
                    <span className="small text-muted">{respuesta.length}/1000</span>
                    <button
                      type="button"
                      className="btn btn-success"
                      onClick={() => void enviarRespuesta(consulta)}
                      disabled={enviando}
                    >
                      {enviando ? "Enviando..." : "Enviar respuesta"}
                    </button>
                  </div>
                </div>
              )}
            </article>
          );
        })
      )}
    </section>
  );
};

export default BandejaContactoUsuario;

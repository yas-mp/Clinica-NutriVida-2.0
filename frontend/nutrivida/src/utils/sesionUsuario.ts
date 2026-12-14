/**
 * Utilidades para leer la sesión del usuario autenticado que se guarda en
 * localStorage (misma estructura usada por Login y RegistroUsuario).
 */

export interface SesionUsuarioContacto {
  nombre: string;
  correo: string;
  rol: string;
}

function leerSesionCruda(): Record<string, unknown> | null {
  if (typeof localStorage === 'undefined') {
    return null;
  }

  for (const clave of ['nutrivida_usuario_activo', 'usuario_sesion']) {
    const valor = localStorage.getItem(clave);
    if (!valor) {
      continue;
    }

    try {
      const parseado: unknown = JSON.parse(valor);
      if (parseado !== null && typeof parseado === 'object') {
        return parseado as Record<string, unknown>;
      }
    } catch {
      // Sesión corrupta: se ignora y se continúa con la siguiente clave.
    }
  }

  return null;
}

/**
 * Retorna la sesión activa solo si pertenece a un PACIENTE o NUTRICIONISTA.
 * Para administradores (o sin sesión) retorna null, ya que ellos usan el
 * panel administrativo.
 */
export function obtenerSesionContacto(): SesionUsuarioContacto | null {
  const datos = leerSesionCruda();
  if (!datos) {
    return null;
  }

  const rolCrudo = String(datos.rol ?? '').trim().toUpperCase();
  const rol = rolCrudo === 'ADMIN' ? 'ADMINISTRADOR' : rolCrudo;

  if (rol !== 'PACIENTE' && rol !== 'NUTRICIONISTA') {
    return null;
  }

  const correo = String(datos.correo ?? '').trim();
  if (!correo) {
    return null;
  }

  const nombreCompleto = `${datos.nombres ?? ''} ${datos.apellidos ?? ''}`
    .replace(/\s+/g, ' ')
    .trim();
  const nombre = nombreCompleto || String(datos.nombre ?? '').trim() || correo;

  return { nombre, correo, rol };
}

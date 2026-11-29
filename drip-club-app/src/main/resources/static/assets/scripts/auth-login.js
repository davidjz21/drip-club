(function () {
  'use strict';

  const K_SESION = 'dripclub_sesion_iniciada';
  const K_USUARIO = 'dripclub_usuario';
  const K_TOKEN = 'dripclub_token';
  const URL_PANEL_ADMIN = '/admin/index.html';
  const URL_CUENTA = '/assets/pages/cuenta.html';

  function resolverDestino(url, rol) {
    if (url) {
      return url.startsWith('/') ? url : '/' + url;
    }
    return (String(rol).toUpperCase() === 'CLIENTE') ? URL_CUENTA : URL_PANEL_ADMIN;
  }

  function haySesion() {
    try {
      return localStorage.getItem(K_SESION) === 'true' &&
        localStorage.getItem(K_USUARIO) !== null &&
        localStorage.getItem(K_TOKEN) !== null;
    } catch (e) {
      return false;
    }
  }

  function mostrarError(form, mensaje) {
    let aviso = form.querySelector('.aviso-sesion');
    if (!aviso) {
      aviso = document.createElement('div');
      aviso.className = 'alert alert-danger py-2 aviso-sesion';
      form.prepend(aviso);
    }
    aviso.textContent = mensaje;
  }

  function extraerMensaje(cuerpo, porDefecto) {
    if (cuerpo && typeof cuerpo === 'object') {
      const textos = Object.values(cuerpo).filter((v) => typeof v === 'string');
      if (textos.length) return textos.join(' - ');
    }
    return porDefecto;
  }

  document.addEventListener('submit', async function (e) {
    const form = e.target;
    if (!(form instanceof HTMLFormElement)) return;
    const esRegistro = form.closest('#registroView');
    const esLogin = form.closest('#loginView, #modalCuentaNav');
    if (!esRegistro && !esLogin) return;

    e.preventDefault();
    e.stopImmediatePropagation();

    form.querySelector('.aviso-sesion')?.remove();

    const correoInput = form.querySelector('input[type="email"]');
    const passInput = form.querySelector('input[type="password"]');
    const correo = correoInput ? correoInput.value.trim().toLowerCase() : '';
    const contrasena = passInput ? passInput.value : '';

    if (esRegistro) {
      const nombreInput = form.querySelector('input[type="text"]');
      const nombre = nombreInput ? nombreInput.value.trim() : '';
      if (!nombre || !correo || !contrasena) {
        return mostrarError(form, 'Por favor completa todos los campos.');
      }

      const botonReg = form.querySelector('button[type="submit"]');
      if (botonReg) botonReg.disabled = true;

      try {
        const respReg = await fetch('/api/usuarios', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ nombre, correo, contrasena })
        });

        if (!respReg.ok) {
          const err = await respReg.json().catch(() => ({}));
          const msg = err.correo || err.mensaje || 'Error al registrar el usuario o el correo ya existe.';
          return mostrarError(form, msg);
        }

        const respLogin = await fetch('/api/auth/login', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ correo, contrasena })
        });

        if (!respLogin.ok) {
          const errLogin = await respLogin.json().catch(() => ({}));
          return mostrarError(form, errLogin.mensaje || 'Registro exitoso, pero ocurrió un error al iniciar sesión.');
        }

        const dataLogin = await respLogin.json();
        localStorage.setItem(K_SESION, 'true');
        localStorage.setItem(K_TOKEN, dataLogin.token);
        localStorage.setItem(K_USUARIO, JSON.stringify({
          idUsuario: dataLogin.idUsuario,
          nombre: dataLogin.nombre,
          correo: dataLogin.correo,
          rol: dataLogin.rol
        }));
        window.location.href = resolverDestino(dataLogin.redirectUrl, dataLogin.rol);
      } catch (err) {
        mostrarError(form, 'No se pudo conectar con el servidor.');
      } finally {
        if (botonReg) botonReg.disabled = false;
      }
      return;
    }

    if (esLogin) {
      if (!correo || !contrasena) {
        return mostrarError(form, 'Ingresa correo y contraseña.');
      }

      const botonLogin = form.querySelector('button[type="submit"]');
      if (botonLogin) botonLogin.disabled = true;

      try {
        const resp = await fetch('/api/auth/login', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ correo, contrasena })
        });

        let cuerpo = null;
        try { cuerpo = await resp.json(); } catch (err) { }

        if (!resp.ok) {
          return mostrarError(form, extraerMensaje(cuerpo, 'Correo o contraseña incorrectos.'));
        }
        if (!cuerpo || cuerpo.idUsuario == null) {
          return mostrarError(form, 'La respuesta del servidor no es válida.');
        }

        localStorage.setItem(K_SESION, 'true');
        localStorage.setItem(K_TOKEN, cuerpo.token);
        localStorage.setItem(K_USUARIO, JSON.stringify({
          idUsuario: cuerpo.idUsuario,
          nombre: cuerpo.nombre,
          correo: cuerpo.correo,
          rol: cuerpo.rol
        }));
        window.location.href = resolverDestino(cuerpo.redirectUrl, cuerpo.rol);
      } catch (err) {
        mostrarError(form, 'No se pudo conectar con el servidor.');
      } finally {
        if (botonLogin) botonLogin.disabled = false;
      }
    }
  }, true);

  document.addEventListener('click', function (e) {
    if (e.target.closest('#navCuenta') && haySesion()) {
      e.preventDefault();
      e.stopImmediatePropagation();
      window.location.href = URL_CUENTA;
    }
  }, true);
})();

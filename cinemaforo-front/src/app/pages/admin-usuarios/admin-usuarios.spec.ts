import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient, HttpErrorResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { of, throwError } from 'rxjs';

import { AdminUsuarios } from './admin-usuarios';
import { Auth } from '../../services/auth';

describe('AdminUsuarios', () => {
  const usuario = { idUsuario: 2, nombre: 'beto', correo: 'beto@cine.cl', rol: 'USUARIO' } as any;
  const datos = {
    nombre: 'beto',
    correo: 'beto@cine.cl',
    contrasena: 'Cine2026!',
    rol: 'USUARIO' as const,
  };
  const fallo = () =>
    throwError(() => new HttpErrorResponse({ status: 500, error: { mensaje: 'Falló' } }));

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [AdminUsuarios],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
  });

  const crear = () => TestBed.createComponent(AdminUsuarios).componentInstance;

  it('valida el formulario y el nombre repetido', () => {
    const auth = TestBed.inject(Auth);
    const alta = spyOn(auth, 'crear');
    const c = crear();
    c.crear();
    expect(alta).not.toHaveBeenCalled();
    expect(c.reglas.length).toBe(4);
    expect(c.esYo(usuario)).toBeFalse();

    spyOn(auth, 'nombreExiste').and.returnValue(true);
    c.form.setValue(datos);
    c.crear();
    expect(c.error).toContain('ya está en uso');
  });

  it('crea un usuario', () => {
    spyOn(TestBed.inject(Auth), 'crear').and.returnValue(of(usuario));
    const c = crear();
    c.form.setValue(datos);
    c.crear();
    expect(c.exito).toContain('beto');
  });

  it('cambia el rol y elimina tras confirmar', () => {
    const auth = TestBed.inject(Auth);
    const cambiar = spyOn(auth, 'cambiarRol').and.returnValue(of(usuario));
    const eliminar = spyOn(auth, 'eliminar').and.returnValue(of(undefined));
    spyOn(window, 'confirm').and.returnValue(true); // responde "sí" sin abrir ventana
    const c = crear();
    c.cambiarRol(usuario, 'ADMIN');
    c.eliminar(usuario);
    expect(cambiar).toHaveBeenCalledWith(usuario, 'ADMIN');
    expect(eliminar).toHaveBeenCalledWith(2);
  });

  it('muestra los errores del servidor', () => {
    const auth = TestBed.inject(Auth);
    spyOn(auth, 'crear').and.returnValue(fallo());
    spyOn(auth, 'cambiarRol').and.returnValue(fallo());
    spyOn(auth, 'eliminar').and.returnValue(fallo());
    spyOn(window, 'confirm').and.returnValue(true);
    const c = crear();
    c.form.setValue(datos);
    c.crear();
    c.cambiarRol(usuario, 'ADMIN');
    c.eliminar(usuario);
    expect(c.error).toBe('Falló');
  });
});

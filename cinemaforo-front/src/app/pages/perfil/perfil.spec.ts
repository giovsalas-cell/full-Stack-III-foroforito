import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient, HttpErrorResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { of, throwError } from 'rxjs';

import { Perfil } from './perfil';
import { Auth } from '../../services/auth';

describe('Perfil', () => {
  const usuario = { idUsuario: 1, nombre: 'ana', correo: 'ana@cine.cl', rol: 'USUARIO' };
  const fallo = () =>
    throwError(() => new HttpErrorResponse({ status: 500, error: { mensaje: 'Falló' } }));

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [Perfil],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
  });

  function crear() {
    sessionStorage.setItem('cf_usuario', JSON.stringify(usuario)); // simula sesión iniciada
    return TestBed.createComponent(Perfil).componentInstance;
  }

  it('no guarda si las contraseñas no coinciden', () => {
    const c = crear();
    const actualizar = spyOn(TestBed.inject(Auth), 'actualizar');
    c.form.patchValue({ contrasena: 'Cine2026!', confirmar: 'otra' });
    c.guardar();
    expect(actualizar).not.toHaveBeenCalled();
    expect(c.reglas.length).toBe(4);
  });

  it('avisa si el nombre ya está en uso', () => {
    const c = crear();
    spyOn(TestBed.inject(Auth), 'nombreExiste').and.returnValue(true);
    c.guardar();
    expect(c.error).toContain('ya está en uso');
  });

  it('actualiza el perfil', () => {
    const c = crear();
    spyOn(TestBed.inject(Auth), 'actualizar').and.returnValue(of(usuario as any));
    c.guardar();
    expect(c.exito).toContain('actualizado');
  });

  it('muestra el error del servidor', () => {
    const c = crear();
    spyOn(TestBed.inject(Auth), 'actualizar').and.returnValue(fallo());
    c.guardar();
    expect(c.error).toBe('Falló');
  });
});

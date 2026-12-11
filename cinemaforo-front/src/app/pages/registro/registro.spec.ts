import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { provideHttpClient, HttpErrorResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { of, throwError } from 'rxjs';

import { Registro } from './registro';
import { Auth } from '../../services/auth';

describe('Registro', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [Registro],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
  });

  // un usuario de ejemplo que cumple todas las reglas
  const datos = {
    nombre: 'ana',
    correo: 'ana@cine.cl',
    contrasena: 'Cine2026!',
    confirmar: 'Cine2026!',
    normas: true,
  };
  const crear = () => TestBed.createComponent(Registro).componentInstance;

  it('no registra si faltan datos', () => {
    const registrar = spyOn(TestBed.inject(Auth), 'registrar');
    const c = crear();
    c.registrar();
    expect(registrar).not.toHaveBeenCalled();
    expect(c.reglas.length).toBe(4); // la lista de 4 reglas de contraseña
  });

  it('avisa si el nombre ya está en uso', () => {
    spyOn(TestBed.inject(Auth), 'nombreExiste').and.returnValue(true);
    const c = crear();
    c.form.setValue(datos);
    c.registrar();
    expect(c.error).toContain('ya está en uso');
  });

  it('crea la cuenta y lleva al login', () => {
    jasmine.clock().install(); // reloj de mentira
    spyOn(TestBed.inject(Auth), 'registrar').and.returnValue(of({} as any));
    const navegar = spyOn(TestBed.inject(Router), 'navigate');
    const c = crear();
    c.form.setValue(datos);
    c.registrar();
    jasmine.clock().tick(1600); // "pasaron" 1,6 segundos
    expect(c.exito).toContain('Cuenta creada');
    expect(navegar).toHaveBeenCalledWith(['/login']);
    jasmine.clock().uninstall();
  });

  it('muestra el error del servidor', () => {
    const fallo = throwError(
      () => new HttpErrorResponse({ status: 500, error: { mensaje: 'Falló' } }),
    );
    spyOn(TestBed.inject(Auth), 'registrar').and.returnValue(fallo);
    const c = crear();
    c.form.setValue(datos);
    c.registrar();
    expect(c.error).toBe('Falló');
  });
});

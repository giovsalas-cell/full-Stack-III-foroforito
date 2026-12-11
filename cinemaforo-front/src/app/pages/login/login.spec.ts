import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { provideHttpClient, HttpErrorResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { of, throwError } from 'rxjs';

import { Login } from './login';
import { Auth } from '../../services/auth';

describe('Login', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [Login],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
  });

  const crear = () => TestBed.createComponent(Login).componentInstance;

  it('no envía un formulario vacío', () => {
    const login = spyOn(TestBed.inject(Auth), 'login');
    const c = crear();
    c.ingresar();
    expect(login).not.toHaveBeenCalled(); // nunca llamó al servidor
    expect(c.form.touched).toBeTrue(); // marcó los campos con error
  });

  it('con datos correctos entra al inicio', () => {
    spyOn(TestBed.inject(Auth), 'login').and.returnValue(of({} as any));
    const navegar = spyOn(TestBed.inject(Router), 'navigate');
    const c = crear();
    c.form.setValue({ correo: 'ana@cine.cl', contrasena: 'Cine2026!' });
    c.ingresar();
    expect(navegar).toHaveBeenCalledWith(['/']);
  });

  it('muestra el error del servidor', () => {
    const fallo = throwError(
      () => new HttpErrorResponse({ status: 500, error: { mensaje: 'Falló' } }),
    );
    spyOn(TestBed.inject(Auth), 'login').and.returnValue(fallo);
    const c = crear();
    c.form.setValue({ correo: 'ana@cine.cl', contrasena: 'mala' });
    c.ingresar();
    expect(c.error).toBe('Falló');
  });
});

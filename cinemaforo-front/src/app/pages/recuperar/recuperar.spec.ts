import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient, HttpErrorResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { of, throwError } from 'rxjs';

import { Recuperar } from './recuperar';
import { Auth } from '../../services/auth';

describe('Recuperar', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [Recuperar],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
  });

  const crear = () => TestBed.createComponent(Recuperar).componentInstance;

  it('no envía un correo inválido', () => {
    const recuperar = spyOn(TestBed.inject(Auth), 'recuperar');
    const c = crear();
    c.enviar();
    expect(recuperar).not.toHaveBeenCalled();
  });

  it('confirma el envío', () => {
    spyOn(TestBed.inject(Auth), 'recuperar').and.returnValue(of(undefined));
    const c = crear();
    c.form.setValue({ correo: 'ana@cine.cl' });
    c.enviar();
    expect(c.enviado).toBeTrue(); // la pantalla cambia a "correo enviado"
  });

  it('muestra el error del servidor', () => {
    const fallo = throwError(
      () => new HttpErrorResponse({ status: 500, error: { mensaje: 'Falló' } }),
    );
    spyOn(TestBed.inject(Auth), 'recuperar').and.returnValue(fallo);
    const c = crear();
    c.form.setValue({ correo: 'ana@cine.cl' });
    c.enviar();
    expect(c.error).toBe('Falló');
  });
});

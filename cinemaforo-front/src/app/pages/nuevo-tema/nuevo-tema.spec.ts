import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { provideHttpClient, HttpErrorResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { of, throwError } from 'rxjs';

import { NuevoTema } from './nuevo-tema';
import { Foro } from '../../services/foro';

describe('NuevoTema', () => {
  const datos = {
    titulo: 'Un buen título',
    idCategoria: 1,
    contenido: 'Contenido suficientemente largo',
  };
  const fallo = () =>
    throwError(() => new HttpErrorResponse({ status: 500, error: { mensaje: 'Falló' } }));

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [NuevoTema],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
  });

  function crear() {
    sessionStorage.setItem(
      'cf_usuario',
      JSON.stringify({ idUsuario: 1, nombre: 'ana', rol: 'USUARIO' }),
    );
    return TestBed.createComponent(NuevoTema).componentInstance;
  }

  it('no publica un formulario vacío', () => {
    const c = crear();
    const crearTema = spyOn(TestBed.inject(Foro), 'crearTema');
    c.publicar();
    expect(crearTema).not.toHaveBeenCalled();
  });

  it('publica y abre el tema nuevo', () => {
    const c = crear();
    spyOn(TestBed.inject(Foro), 'crearTema').and.returnValue(of({ idTema: 9 } as any));
    const navegar = spyOn(TestBed.inject(Router), 'navigate');
    c.form.setValue(datos);
    c.publicar();
    expect(navegar).toHaveBeenCalledWith(['/tema', 9]);
  });

  it('muestra el error del servidor', () => {
    const c = crear();
    spyOn(TestBed.inject(Foro), 'crearTema').and.returnValue(fallo());
    c.form.setValue(datos);
    c.publicar();
    expect(c.error).toBe('Falló');
  });
});

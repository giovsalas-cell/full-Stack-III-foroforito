import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient, HttpErrorResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { of, throwError } from 'rxjs';

import { Inicio } from './inicio';
import { Foro } from '../../services/foro';

describe('Inicio', () => {
  const temas = [
    { idTema: 1, titulo: 'Viejo', fecha: '2026-01-01', idUsuario: 1, contenido: 'Texto' },
    { idTema: 2, titulo: 'Nuevo', fecha: '2026-02-01', idUsuario: 1, contenido: 'Texto' },
  ] as any[];
  const fallo = () =>
    throwError(() => new HttpErrorResponse({ status: 500, error: { mensaje: 'Falló' } }));

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [Inicio],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
  });

  function crear() {
    const fixture = TestBed.createComponent(Inicio);
    fixture.detectChanges();
    return fixture.componentInstance;
  }

  it('muestra primero los temas más nuevos', () => {
    spyOn(TestBed.inject(Foro), 'temas').and.returnValue(of(temas));
    const c = crear();
    expect(c.temas()[0].titulo).toBe('Nuevo');
    expect(c.autor(temas[0])).toBe('Usuario 1');
  });

  it('filtra por texto, categoría o populares', () => {
    const foro = TestBed.inject(Foro);
    spyOn(foro, 'temas').and.returnValue(of([]));
    const buscar = spyOn(foro, 'buscar').and.returnValue(of([]));
    const porCategoria = spyOn(foro, 'porCategoria').and.returnValue(of([]));
    const populares = spyOn(foro, 'populares').and.returnValue(of(temas));
    const c = crear();

    c.q.set('alien');
    c.cargar();
    expect(buscar).toHaveBeenCalledWith('alien');

    c.q.set('');
    c.cat.set(2);
    c.cargar();
    expect(porCategoria).toHaveBeenCalledWith(2);

    c.cat.set(null);
    c.cambiarOrden(true);
    expect(populares).toHaveBeenCalled();
    expect(c.temas()[0].titulo).toBe('Viejo'); // en "populares" no se reordena
  });

  it('muestra el error del servidor', () => {
    spyOn(TestBed.inject(Foro), 'temas').and.returnValue(fallo());
    expect(crear().error()).toBe('Falló');
  });
});

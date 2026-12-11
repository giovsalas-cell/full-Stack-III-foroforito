import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient, HttpErrorResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { of, throwError } from 'rxjs';

import { AdminTemas } from './admin-temas';
import { Admin } from '../../services/admin';

describe('AdminTemas', () => {
  const lista = [
    { idTema: 1, titulo: 'A', estado: 'ACTIVO', idUsuario: 1 },
    { idTema: 2, titulo: 'B', estado: 'BANEADO', idUsuario: 1 },
  ] as any[];
  const fallo = () =>
    throwError(() => new HttpErrorResponse({ status: 500, error: { mensaje: 'Falló' } }));

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [AdminTemas],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
  });

  function crear() {
    const fixture = TestBed.createComponent(AdminTemas);
    fixture.detectChanges();
    return fixture.componentInstance;
  }

  it('lista y filtra por estado', () => {
    spyOn(TestBed.inject(Admin), 'temasTodos').and.returnValue(of(lista));
    const c = crear();
    expect(c.visibles().length).toBe(2);
    c.cambiarFiltro('BANEADO');
    expect(c.visibles().length).toBe(1);
    expect(c.autor(1)).toBe('Usuario 1');
  });

  it('banea y reactiva', () => {
    const admin = TestBed.inject(Admin);
    const cargar = spyOn(admin, 'temasTodos').and.returnValue(of(lista));
    const banear = spyOn(admin, 'banearTema').and.returnValue(of(lista[0]));
    const reactivar = spyOn(admin, 'reactivarTema').and.returnValue(of(lista[1]));
    const c = crear();
    c.banear(lista[0]);
    c.reactivar(lista[1]);
    expect(banear).toHaveBeenCalledWith(1);
    expect(reactivar).toHaveBeenCalledWith(2);
    expect(cargar).toHaveBeenCalledTimes(3); // al abrir + después de banear + después de reactivar
  });

  it('muestra los errores del servidor', () => {
    const admin = TestBed.inject(Admin);
    spyOn(admin, 'temasTodos').and.returnValue(fallo());
    spyOn(admin, 'banearTema').and.returnValue(fallo());
    spyOn(admin, 'reactivarTema').and.returnValue(fallo());
    const c = crear();
    expect(c.error()).toBe('Falló');
    c.banear(lista[0]);
    c.reactivar(lista[1]);
    expect(c.error()).toBe('Falló');
  });
});

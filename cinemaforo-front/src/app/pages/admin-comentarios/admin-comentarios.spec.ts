import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient, HttpErrorResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { of, throwError } from 'rxjs';

import { AdminComentarios } from './admin-comentarios';
import { Admin } from '../../services/admin';

describe('AdminComentarios', () => {
  const lista = [
    { idComentario: 1, contenido: 'A', estado: 'ACTIVO', idUsuario: 1, idTema: 1 },
    { idComentario: 2, contenido: 'B', estado: 'BANEADO', idUsuario: 1, idTema: 1 },
  ] as any[];
  const fallo = () =>
    throwError(() => new HttpErrorResponse({ status: 500, error: { mensaje: 'Falló' } }));

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [AdminComentarios],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
  });

  function crear() {
    const fixture = TestBed.createComponent(AdminComentarios);
    fixture.detectChanges();
    return fixture.componentInstance;
  }

  it('lista y filtra por estado', () => {
    spyOn(TestBed.inject(Admin), 'comentariosTodos').and.returnValue(of(lista));
    const c = crear();
    expect(c.visibles().length).toBe(2);
    c.cambiarFiltro('BANEADO');
    expect(c.visibles().length).toBe(1);
    expect(c.autor(1)).toBe('Usuario 1');
  });

  it('banea y reactiva', () => {
    const admin = TestBed.inject(Admin);
    const cargar = spyOn(admin, 'comentariosTodos').and.returnValue(of(lista));
    const banear = spyOn(admin, 'banearComentario').and.returnValue(of(lista[0]));
    const reactivar = spyOn(admin, 'reactivarComentario').and.returnValue(of(lista[1]));
    const c = crear();
    c.banear(lista[0]);
    c.reactivar(lista[1]);
    expect(banear).toHaveBeenCalledWith(1);
    expect(reactivar).toHaveBeenCalledWith(2);
    expect(cargar).toHaveBeenCalledTimes(3);
  });

  it('muestra los errores del servidor', () => {
    const admin = TestBed.inject(Admin);
    spyOn(admin, 'comentariosTodos').and.returnValue(fallo());
    spyOn(admin, 'banearComentario').and.returnValue(fallo());
    spyOn(admin, 'reactivarComentario').and.returnValue(fallo());
    const c = crear();
    expect(c.error()).toBe('Falló');
    c.banear(lista[0]);
    c.reactivar(lista[1]);
    expect(c.error()).toBe('Falló');
  });
});

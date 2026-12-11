import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { Admin } from './admin';

describe('AdminService', () => {
  let service: Admin;
  let http: HttpTestingController;
  const base = 'http://localhost:8083/api/admin';

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(Admin);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('junta los temas activos y baneados, ordenados por id', () => {
    let ids: number[] = [];
    service.temasTodos().subscribe((lista) => (ids = lista.map((t) => t.idTema)));

    http.expectOne(`${base}/temas?estado=ACTIVO`).flush([{ idTema: 3 }]);
    http.expectOne(`${base}/temas?estado=BANEADO`).flush([{ idTema: 1 }]);

    expect(ids).toEqual([1, 3]);
  });

  it('junta los comentarios activos y baneados, ordenados por id', () => {
    let ids: number[] = [];
    service.comentariosTodos().subscribe((lista) => (ids = lista.map((c) => c.idComentario)));

    http.expectOne(`${base}/comentarios?estado=ACTIVO`).flush([{ idComentario: 8 }]);
    http.expectOne(`${base}/comentarios?estado=BANEADO`).flush([{ idComentario: 2 }]);

    expect(ids).toEqual([2, 8]);
  });

  it('banea y reactiva un tema', () => {
    service.banearTema(5).subscribe();
    service.reactivarTema(5).subscribe();

    expect(http.expectOne(`${base}/temas/5/banear`).request.method).toBe('PUT');
    expect(http.expectOne(`${base}/temas/5/reactivar`).request.method).toBe('PUT');
  });

  it('banea y reactiva un comentario', () => {
    service.banearComentario(7).subscribe();
    service.reactivarComentario(7).subscribe();

    expect(http.expectOne(`${base}/comentarios/7/banear`).request.method).toBe('PUT');
    expect(http.expectOne(`${base}/comentarios/7/reactivar`).request.method).toBe('PUT');
  });
});

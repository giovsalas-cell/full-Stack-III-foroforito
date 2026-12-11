import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { Foro } from './foro';

describe('Foro', () => {
  let service: Foro;
  let http: HttpTestingController;
  const base = 'http://localhost:8082/api';

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(Foro);
    http = TestBed.inject(HttpTestingController);

    // al crearse, el servicio pide las categorías: respondemos nosotros
    http
      .expectOne(`${base}/categorias`)
      .flush([{ idCategoria: 1, nombre: 'Terror', descripcion: '' }]);
  });

  afterEach(() => http.verify()); // no debe quedar ninguna petición sin revisar

  it('entrega el nombre de una categoría', () => {
    expect(service.categoriaNombre(1)).toBe('Terror');
    expect(service.categoriaNombre(99)).toBe('');
  });

  it('pide las listas de temas a la dirección correcta', () => {
    service.temas().subscribe();
    service.populares().subscribe();
    service.porCategoria(1).subscribe();
    service.obtenerTema(5).subscribe();
    service.comentarios(5).subscribe();

    http.expectOne(`${base}/temas`).flush([]);
    http.expectOne(`${base}/temas/populares`).flush([]);
    http.expectOne(`${base}/temas/categoria/1`).flush([]);
    http.expectOne(`${base}/temas/5`).flush({});
    http.expectOne(`${base}/temas/5/comentarios`).flush([]);
  });

  it('busca temas por texto', () => {
    service.buscar('alien').subscribe();

    const peticion = http.expectOne(`${base}/temas/buscar?texto=alien`);
    expect(peticion.request.method).toBe('GET');
    peticion.flush([]);
  });

  it('crea un tema quitando los espacios sobrantes', () => {
    service
      .crearTema({ titulo: '  Hola ', contenido: ' Mundo ', idUsuario: 1, idCategoria: 1 })
      .subscribe();

    const peticion = http.expectOne(`${base}/temas`);
    expect(peticion.request.method).toBe('POST');
    expect(peticion.request.body.titulo).toBe('Hola');
    expect(peticion.request.body.contenido).toBe('Mundo');
    peticion.flush({});
  });

  it('publica un comentario', () => {
    service.comentar(5, ' Buena película ', 1).subscribe();

    const peticion = http.expectOne(`${base}/temas/5/comentarios`);
    expect(peticion.request.method).toBe('POST');
    expect(peticion.request.body).toEqual({ contenido: 'Buena película', idUsuario: 1 });
    peticion.flush({});
  });
});

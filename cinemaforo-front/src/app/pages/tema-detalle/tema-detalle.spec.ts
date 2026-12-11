import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { provideHttpClient, HttpErrorResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { of, throwError } from 'rxjs';

import { TemaDetalle } from './tema-detalle';
import { Foro } from '../../services/foro';

describe('TemaDetalle', () => {
  const tema = {
    idTema: 5,
    titulo: 'Alien',
    contenido: 'Texto',
    fecha: '2026-01-01',
    estado: 'ACTIVO',
    idUsuario: 1,
    categoria: 'Terror',
    totalComentarios: 1,
  };
  const comentario = {
    idComentario: 1,
    contenido: 'Genial',
    fecha: '2026-01-02',
    estado: 'ACTIVO',
    idUsuario: 1,
    idTema: 5,
  };
  const fallo = () =>
    throwError(() => new HttpErrorResponse({ status: 500, error: { mensaje: 'Falló' } }));

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [TemaDetalle],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        // ruta falsa: "el id de la dirección es 5"
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: '5' }) } },
        },
      ],
    });
    const foro = TestBed.inject(Foro);
    spyOn(foro, 'obtenerTema').and.returnValue(of(tema as any));
    spyOn(foro, 'comentarios').and.returnValue(of([comentario]));
  });

  function crear(conSesion = true) {
    if (conSesion) {
      sessionStorage.setItem(
        'cf_usuario',
        JSON.stringify({ idUsuario: 1, nombre: 'ana', rol: 'USUARIO' }),
      );
    }
    const fixture = TestBed.createComponent(TemaDetalle);
    fixture.detectChanges();
    return fixture.componentInstance;
  }

  it('carga el tema y sus comentarios', () => {
    const c = crear();
    expect(c.idTema).toBe(5);
    expect(c.tema()?.titulo).toBe('Alien');
    expect(c.comentarios().length).toBe(1);
    expect(c.autor(1)).toBe('Usuario 1');
  });

  it('no comenta sin sesión', () => {
    const comentar = spyOn(TestBed.inject(Foro), 'comentar');
    crear(false).comentar();
    expect(comentar).not.toHaveBeenCalled();
  });

  it('valida el texto del comentario', () => {
    const comentar = spyOn(TestBed.inject(Foro), 'comentar');
    const c = crear();
    c.comentar();
    expect(comentar).not.toHaveBeenCalled();
    expect(c.texto.touched).toBeTrue();
  });

  it('publica el comentario y limpia el campo', () => {
    spyOn(TestBed.inject(Foro), 'comentar').and.returnValue(of(comentario));
    const c = crear();
    c.texto.setValue('Muy buena');
    c.comentar();
    expect(c.texto.value).toBe('');
  });

  it('muestra el error al comentar', () => {
    spyOn(TestBed.inject(Foro), 'comentar').and.returnValue(fallo());
    const c = crear();
    c.texto.setValue('Muy buena');
    c.comentar();
    expect(c.errorComentario()).toBe('Falló');
  });
});

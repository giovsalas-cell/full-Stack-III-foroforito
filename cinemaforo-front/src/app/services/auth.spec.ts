import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { Auth } from './auth';

describe('Auth', () => {
  let service: Auth;
  let http: HttpTestingController;
  const base = 'http://localhost:8081/api/usuarios';
  const ana = {
    idUsuario: 1,
    nombre: 'Ana',
    correo: 'ana@cine.cl',
    rol: 'ADMIN' as const,
    fechaRegistro: '',
  };

  beforeEach(() => {
    sessionStorage.clear(); // empezamos sin sesión guardada
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(Auth);
    http = TestBed.inject(HttpTestingController);

    // al crearse, el servicio pide la lista de usuarios: respondemos nosotros
    http.expectOne({ method: 'GET', url: base }).flush([ana]);
  });

  afterEach(() => http.verify());

  it('inicia y cierra sesión', () => {
    service.login('ana@cine.cl', 'Cine2026!').subscribe();
    http.expectOne(`${base}/login`).flush(ana);
    expect(service.usuarioActual?.nombre).toBe('Ana');
    expect(service.esAdmin).toBeTrue();

    service.logout();
    expect(service.usuarioActual).toBeNull();
  });

  it('busca nombres de usuario', () => {
    expect(service.nombreDe(1)).toBe('Ana');
    expect(service.nombreDe(9)).toBe('Usuario 9');
    expect(service.nombreExiste(' ana ')).toBeTrue();
    expect(service.nombreExiste('ana', 1)).toBeFalse();
  });

  // responde la lista de usuarios que el servicio vuelve a pedir
  const responderLista = () => http.expectOne({ method: 'GET', url: base }).flush([ana]);

  it('registra un usuario con el rol USUARIO', () => {
    service.registrar(' beto ', 'beto@cine.cl', 'Cine2026!').subscribe();
    const peticion = http.expectOne({ method: 'POST', url: base });
    expect(peticion.request.body.nombre).toBe('beto'); // sin espacios
    expect(peticion.request.body.idRol).toBe(1); // 1 = USUARIO
    peticion.flush(ana);
    responderLista();
  });

  it('actualiza al usuario y su sesión', () => {
    service.login('ana@cine.cl', 'x').subscribe();
    http.expectOne(`${base}/login`).flush(ana);

    service
      .actualizar(1, {
        nombre: 'Anita',
        correo: ana.correo,
        rol: 'ADMIN',
        contrasena: 'Nueva2026!',
      })
      .subscribe();
    const peticion = http.expectOne(`${base}/1`);
    expect(peticion.request.body.contrasena).toBe('Nueva2026!');
    peticion.flush({ ...ana, nombre: 'Anita' });
    responderLista();
    expect(service.usuarioActual?.nombre).toBe('Anita');
  });

  it('cambia el rol, elimina y recupera la contraseña', () => {
    service.cambiarRol(ana, 'USUARIO').subscribe();
    http.expectOne(`${base}/1`).flush(ana);
    responderLista();

    service.eliminar(1).subscribe();
    http.expectOne({ method: 'DELETE', url: `${base}/1` }).flush(null);
    responderLista();

    service.recuperar('ana@cine.cl').subscribe();
    const peticion = http.expectOne(`${base}/recuperar`);
    expect(peticion.request.body).toEqual({ correo: 'ana@cine.cl' });
    peticion.flush(null);
  });
});

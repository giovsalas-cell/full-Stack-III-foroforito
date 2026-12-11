import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

import { Navbar } from './navbar';

describe('Navbar', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [Navbar],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
  });

  const crear = () => TestBed.createComponent(Navbar).componentInstance;

  it('busca usando el texto sin espacios', () => {
    const navegar = spyOn(TestBed.inject(Router), 'navigate');
    crear().buscar('  alien ');
    expect(navegar).toHaveBeenCalledWith(
      ['/'],
      jasmine.objectContaining({ queryParams: { q: 'alien' } }),
    );
  });

  it('cierra la sesión y vuelve al inicio', () => {
    sessionStorage.setItem('cf_usuario', JSON.stringify({ idUsuario: 1, rol: 'ADMIN' }));
    const navegar = spyOn(TestBed.inject(Router), 'navigate');
    crear().salir();
    expect(sessionStorage.getItem('cf_usuario')).toBeNull();
    expect(navegar).toHaveBeenCalledWith(['/']);
  });
});

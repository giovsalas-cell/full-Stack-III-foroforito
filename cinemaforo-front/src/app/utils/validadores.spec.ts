import { FormControl, FormGroup } from '@angular/forms';
import { coinciden, contrasenaSegura } from './validadores';

describe('Validadores', () => {
  // grupo de pruebas
  it('acepta una contraseña segura', () => {
    // una prueba
    const campo = new FormControl('Cine2026!'); // preparar
    expect(contrasenaSegura(campo)).toBeNull(); // ejecutar y comprobar
  });

  it('rechaza una contraseña débil', () => {
    const campo = new FormControl('abc');
    expect(contrasenaSegura(campo)).toEqual({ insegura: true });
  });

  it('acepta cuando las dos contraseñas coinciden', () => {
    const formulario = new FormGroup({
      contrasena: new FormControl('Cine2026!'),
      confirmar: new FormControl('Cine2026!'),
    });
    expect(coinciden(formulario)).toBeNull();
  });

  it('avisa cuando las contraseñas son distintas', () => {
    const formulario = new FormGroup({
      contrasena: new FormControl('Cine2026!'),
      confirmar: new FormControl('Otra2026!'),
    });
    expect(coinciden(formulario)).toEqual({ noCoinciden: true });
  });
});

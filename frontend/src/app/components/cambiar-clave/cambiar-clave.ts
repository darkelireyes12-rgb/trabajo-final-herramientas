import { Component, inject, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { mensajeError } from '../../core/errores';
import { Campo } from '../campo/campo';

@Component({
  selector: 'app-cambiar-clave',
  imports: [ReactiveFormsModule, Campo],
  templateUrl: './cambiar-clave.html',
})
export class CambiarClave {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);

  listo = output<string>();
  cancelar = output<void>();

  error = signal('');
  enviando = signal(false);

  form = this.fb.nonNullable.group({
    claveActual: ['', Validators.required],
    nuevaClave: ['', [Validators.required, Validators.minLength(6)]],
    confirmar: ['', Validators.required],
  });

  guardar() {
    this.error.set('');
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const v = this.form.getRawValue();
    if (v.nuevaClave !== v.confirmar) {
      this.error.set('La confirmación no coincide con la nueva contraseña.');
      return;
    }

    this.enviando.set(true);
    this.auth.cambiarMiClave({ claveActual: v.claveActual, nuevaClave: v.nuevaClave }).subscribe({
      next: () => this.listo.emit('Tu contraseña fue actualizada.'),
      error: (e) => {
        this.error.set(mensajeError(e));
        this.enviando.set(false);
      },
    });
  }
}

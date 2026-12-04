import { Component, inject, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { mensajeError } from '../../core/errores';
import { Campo } from '../campo/campo';

@Component({
  selector: 'app-editar-perfil',
  imports: [ReactiveFormsModule, Campo],
  templateUrl: './editar-perfil.html',
})
export class EditarPerfil {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);

  listo = output<string>();
  cancelar = output<void>();

  error = signal('');
  enviando = signal(false);

  form = this.fb.nonNullable.group({
    telefono: [this.auth.usuario()?.telefono ?? '', Validators.required],
    talla: this.fb.control<number | null>(this.auth.usuario()?.talla ?? null, [
      Validators.required,
      Validators.min(50),
      Validators.max(250),
    ]),
    peso: this.fb.control<number | null>(this.auth.usuario()?.peso ?? null, [
      Validators.required,
      Validators.min(1),
      Validators.max(999),
    ]),
  });

  guardar() {
    this.error.set('');
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const v = this.form.getRawValue();
    this.enviando.set(true);
    this.auth
      .actualizarPerfil({ telefono: v.telefono, peso: Number(v.peso), talla: Number(v.talla) })
      .subscribe({
        next: () => this.listo.emit('Tus datos fueron actualizados.'),
        error: (e) => {
          this.error.set(mensajeError(e));
          this.enviando.set(false);
        },
      });
  }
}

import { DecimalPipe } from '@angular/common';
import { Component, inject, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { mensajeError } from '../../core/errores';
import { Plan } from '../../core/models';
import { SEDES } from '../../data/gym';
import { PlanService } from '../../services/plan.service';

@Component({
  selector: 'app-cambiar-plan',
  imports: [ReactiveFormsModule, DecimalPipe],
  templateUrl: './cambiar-plan.html',
})
export class CambiarPlan {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private planService = inject(PlanService);

  listo = output<string>();
  cancelar = output<void>();

  sedes = SEDES;
  planes = signal<Plan[]>([]);
  error = signal('');
  enviando = signal(false);

  // true si ya tiene membresía (cambia de plan) o false si se vuelve a inscribir
  tienePlan = !!this.auth.usuario()?.plan;

  form = this.fb.nonNullable.group({
    planId: this.fb.control<number | null>(this.auth.usuario()?.planId ?? null, Validators.required),
    sede: [this.auth.usuario()?.sede ?? '', Validators.required],
  });

  constructor() {
    this.planService.listar().subscribe({
      next: (lista) => this.planes.set(lista),
      error: (e) => this.error.set(mensajeError(e)),
    });
  }

  guardar() {
    this.error.set('');
    const { planId, sede } = this.form.getRawValue();
    if (this.form.invalid || planId === null) {
      this.form.markAllAsTouched();
      return;
    }

    this.enviando.set(true);
    this.auth.cambiarPlan({ planId, sede }).subscribe({
      next: () => this.listo.emit(this.tienePlan ? 'Tu plan fue actualizado.' : 'Tu membresía fue activada.'),
      error: (e) => {
        this.error.set(mensajeError(e));
        this.enviando.set(false);
      },
    });
  }
}

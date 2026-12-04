import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { CambiarClave } from '../../components/cambiar-clave/cambiar-clave';
import { CambiarPlan } from '../../components/cambiar-plan/cambiar-plan';
import { EditarPerfil } from '../../components/editar-perfil/editar-perfil';
import { AuthService } from '../../core/auth.service';
import { mensajeError } from '../../core/errores';

function calcularImc(peso: number | null | undefined, talla: number | null | undefined) {
  if (!peso || !talla) {
    return null;
  }

  const metros = talla / 100;
  const valor = peso / (metros * metros);

  let categoria = 'Obesidad';
  let color = 'bg-danger';
  if (valor < 18.5) {
    categoria = 'Bajo peso';
    color = 'bg-info text-dark';
  } else if (valor < 25) {
    categoria = 'Peso normal';
    color = 'bg-success';
  } else if (valor < 30) {
    categoria = 'Sobrepeso';
    color = 'bg-warning text-dark';
  }

  return { valor, categoria, color };
}

@Component({
  selector: 'app-perfil',
  imports: [EditarPerfil, CambiarClave, CambiarPlan],
  templateUrl: './perfil.html',
})
export class Perfil {
  private auth = inject(AuthService);
  private router = inject(Router);

  usuario = this.auth.usuario;
  panel = signal<'datos' | 'clave' | 'plan' | null>(null);
  mensaje = signal('');
  error = signal('');

  imc = computed(() => calcularImc(this.usuario()?.peso, this.usuario()?.talla));

  abrir(panel: 'datos' | 'clave' | 'plan') {
    this.mensaje.set('');
    this.error.set('');
    this.panel.set(panel);
  }

  cerrar(mensaje = '') {
    this.panel.set(null);
    this.mensaje.set(mensaje);
  }

  darDeBaja() {
    if (!confirm('¿Dar de baja tu membresía? Podrás elegir un plan de nuevo cuando quieras.')) {
      return;
    }
    this.error.set('');
    this.mensaje.set('');

    this.auth.darDeBaja().subscribe({
      next: () => this.mensaje.set('Tu membresía fue dada de baja.'),
      error: (e) => this.error.set(mensajeError(e)),
    });
  }

  cerrarSesion() {
    this.auth.cerrarSesion();
    this.router.navigate(['/login'], { queryParams: { logout: 1 } });
  }
}

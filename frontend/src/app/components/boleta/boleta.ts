import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { DatosBoleta } from '../../core/models';

@Component({
  selector: 'app-boleta',
  imports: [DatePipe, DecimalPipe],
  templateUrl: './boleta.html',
})
export class Boleta {
  boleta = input.required<DatosBoleta>();
  continuar = output<void>();

  // Abre el diálogo del navegador: ahí se puede imprimir o elegir "Guardar como PDF"
  imprimir() {
    window.print();
  }
}

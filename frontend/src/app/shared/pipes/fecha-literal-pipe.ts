//se utilizaba antes
/*import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'fechaLiteral',
  standalone: true
})
export class FechaLiteralPipe implements PipeTransform {
  transform(value: Date | string = new Date()): string {
    const fecha = new Date(value);
    const opciones: Intl.DateTimeFormatOptions = {
      weekday: 'long',
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    };
    const fechaFormateada = fecha.toLocaleDateString('es-ES', opciones);
    return fechaFormateada.charAt(0).toUpperCase() + fechaFormateada.slice(1);
  }
}*/
//nuevo este jal ala fache del backend 
import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'fechaLiteral',
  standalone: true,
})
export class FechaLiteralPipe implements PipeTransform {
  // Formatea una fecha recibida; no obtiene la fecha actual del equipo.
  transform(
    value: string | null | undefined,
    zona = 'America/La_Paz',
  ): string {
    if (!value) return '';

    const fecha = new Date(value);

    if (Number.isNaN(fecha.getTime())) {
      return '';
    }

    const texto = new Intl.DateTimeFormat('es-ES', {
      timeZone: zona,
      weekday: 'long',
      year: 'numeric',
      month: 'long',
      day: 'numeric',
    }).format(fecha);

    return texto.charAt(0).toUpperCase() + texto.slice(1);
  }
}
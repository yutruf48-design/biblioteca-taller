// Importamos las herramientas para definir el componente,
// acceder al diálogo HTML y gestionar su ciclo de vida.
import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  ViewChild,
  input,
  output,
} from '@angular/core';

// Relaciona el componente con su etiqueta, plantilla y estilos.
@Component({
  selector: 'app-modal',
  standalone: true,
  templateUrl: './modal.html',
  styleUrl: './modal.css',
})
export class ModalComponent implements AfterViewInit, OnDestroy {
  // Genera un identificador diferente para el título de cada modal.
  // Se utiliza para relacionar la ventana con su nombre accesible.
  private static nextId = 0;
  titleId = `app-modal-title-${++ModalComponent.nextId}`;

  // Recibe el título y el estado de carga desde el componente padre.
  title = input.required<string>();
  busy = input(false);

  // Avisa al padre cuando el usuario solicita cerrar la ventana.
  closed = output<void>();

  // Obtiene una referencia al elemento marcado como #dialog en el HTML.
  @ViewChild('dialog', { static: true })
  dialog!: ElementRef<HTMLDialogElement>;

  // Recuerda qué elemento tenía el foco antes de abrir la ventana.
  private previous = document.activeElement as HTMLElement | null;

  // Abre el diálogo cuando Angular termina de crear su vista.
  ngAfterViewInit(): void {
    this.dialog.nativeElement.showModal();
  }

  // Intercepta el cierre con Escape.
  // Solo solicita cerrar cuando no hay una operación en curso.
  cancel(event: Event): void {
    event.preventDefault();

    if (!this.busy()) {
      this.closed.emit();
    }
  }

  // Cierra el diálogo y devuelve el foco al elemento anterior.
  ngOnDestroy(): void {
    this.dialog.nativeElement.close();
    this.previous?.focus();
  }
}
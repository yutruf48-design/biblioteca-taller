import { Component, input } from '@angular/core';

@Component({
  selector: 'app-field-error',
  standalone: true,

  template: `
    @if (message()) {
      <small class="field-error" role="status">
        {{ message() }}
      </small>
    }
  `,

  styles: `
    .field-error {
      display: block;
      margin-top: .35rem;
      color: #c70000;
      font-weight: 600;
      white-space: pre-line;
    }
  `,
})
export class FieldErrorComponent {
  message = input('');
}
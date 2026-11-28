import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-content-placeholder',
  standalone: true,
  templateUrl: './content-placeholder.html',
  styleUrl: './content-placeholder.css'
})
export class ContentPlaceholderComponent {
  route = inject(ActivatedRoute);
  currentRoute = this.route.snapshot.url.join('/');
}
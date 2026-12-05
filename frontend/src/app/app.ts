import { Component, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterOutlet } from '@angular/router';
import { HealthService } from './core/health/health.service';

type ServerStatus = 'checking' | 'ok' | 'error';

@Component({
  imports: [MatButtonModule, RouterOutlet],
  selector: 'app-root',
  templateUrl: './app.html',
})

export class App {
  private readonly healthService = inject(HealthService);

  protected readonly serverStatus = signal<ServerStatus>('checking');

  // Temporary sample data to check the theme
  protected readonly metSkills = signal(['Redacción', 'Redes sociales']);

  protected readonly missingSkills = signal(['Google Analytics']);

  constructor() {
    this.healthService.getHealth().subscribe({
      next: (health) => this.serverStatus.set(health.status === 'UP' ? 'ok' : 'error'),
      error: () => this.serverStatus.set('error'),
    });
  }
}
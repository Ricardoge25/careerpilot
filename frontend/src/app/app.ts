import { Component, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterOutlet } from '@angular/router';
import { HealthService } from './core/health/health.service';

type ServerStatus = 'checking' | 'waking' | 'ok' | 'error';

// After this long without an answer we assume the free server is waking up
const WAKING_NOTICE_DELAY_MS = 3000;

@Component({
  imports: [MatButtonModule, RouterOutlet],
  selector: 'app-root',
  templateUrl: './app.html',
})
export class App {
  private readonly healthService = inject(HealthService)
  private wakingTimer: ReturnType<typeof setTimeout> | undefined;

  protected readonly serverStatus = signal<ServerStatus>('checking');

  // Temporary sample data to check the theme
  protected readonly metSkills = signal(['Redacción', 'Redes sociales']);

  protected readonly missingSkills = signal(['Google Analytics']);

  constructor() {
    this.checkServer();
  }

  protected checkServer(): void {
    this.serverStatus.set('checking');
    this.wakingTimer = setTimeout(() => {
      if (this.serverStatus() === 'checking') {
        this.serverStatus.set('waking');
      }
    }, WAKING_NOTICE_DELAY_MS);

    this.healthService.getHealth().subscribe({
      next: (health) => this.finishCheck(health.status === 'UP' ? 'ok' : 'error'),
      error: () => this.finishCheck('error'),
    });
  }

  private finishCheck(status: 'ok' | 'error'): void {
    clearTimeout(this.wakingTimer);
    this.serverStatus.set(status);
  }
}
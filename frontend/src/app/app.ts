import { Component, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterOutlet } from '@angular/router';

@Component({
  imports: [MatButtonModule, RouterOutlet],
  selector: 'app-root',
  templateUrl: './app.html',
})
export class App {
  // Temporary sample data to check the theme
  protected readonly metSkills = signal(['Redacción', 'Redes sociales']);
  protected readonly missingSkills = signal(['Google Analytics']);
}

import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../environments/environment';
import { Health, HealthService } from './health.service';

describe('HealthService', () => {
  it('should request the health endpoint', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(),
        provideHttpClientTesting()
      ],
    });
    const service = TestBed.inject(HealthService);
    const http = TestBed.inject(HttpTestingController);
    let received: Health | undefined;

    service.getHealth().subscribe((health) => (received = health));

    const request = http.expectOne(`${environment.apiUrl}/api/health`);
    expect(request.request.method).toBe('GET');
    request.flush({ status: 'UP' });

    expect(received).toEqual({ status: 'UP' });
    http.verify();
  });
});
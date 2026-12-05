import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
  TestRequest,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../environments/environment';
import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
  });

  async function renderWith(respond: (request: TestRequest) => void): Promise<HTMLElement> {
    const fixture = TestBed.createComponent(App);
    const http = TestBed.inject(HttpTestingController);
    respond(http.expectOne(`${environment.apiUrl}/api/health`));
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('should render the page heading', async () => {
    const page = await renderWith((request) => request.flush({ status: 'UP' }));

    expect(page.querySelector('h1')?.textContent).toContain('Tus postulaciones');
  });

  it('should show that the server is OK', async () => {
    const page = await renderWith((request) => request.flush({ status: 'UP' }));

    expect(page.querySelector('[role="status"]')?.textContent).toContain('Servidor: OK');
  });

  it('should show an error when the server does not respond', async () => {
    const page = await renderWith((request) => request.error(new ProgressEvent('error')));

    expect(page.querySelector('[role="status"]')?.textContent).toContain('No pudimos conectar');
  });
});

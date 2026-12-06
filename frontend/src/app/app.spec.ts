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

  afterEach(() => {
    vi.useRealTimers();
  });

  it('should tell the user the server is waking up when it is slow', () => {
    vi.useFakeTimers();
    const fixture = TestBed.createComponent(App);
    TestBed.inject(HttpTestingController).expectOne(`${environment.apiUrl}/api/health`);

    vi.advanceTimersByTime(3000);
    fixture.detectChanges();

    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('[role="status"]')?.textContent).toContain('despertando');
  });

  it('should check again when the retry button is pressed', async () => {
    const fixture = TestBed.createComponent(App);
    const http = TestBed.inject(HttpTestingController);
    http.expectOne(`${environment.apiUrl}/api/health`).error(new ProgressEvent('error'));
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    const retry = Array.from(page.querySelectorAll('button')).find((button) =>
      button.textContent?.includes('Comprobar de nuevo'),
    );
    expect(retry).toBeDefined();
    retry?.click();
    http.expectOne(`${environment.apiUrl}/api/health`).flush({ status: 'UP' });
    await fixture.whenStable();

    expect(page.querySelector('[role="status"]')?.textContent).toContain('Servidor: OK');
  });
});

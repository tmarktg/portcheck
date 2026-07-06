import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { AuthService } from './auth.service';
import { environment } from '../../environments/environment';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('is not authenticated before logging in', () => {
    expect(service.isAuthenticated()).toBeFalse();
    expect(service.getToken()).toBeNull();
  });

  it('POSTs credentials and stores the resulting session on success', () => {
    const futureExpiry = new Date(Date.now() + 60 * 60 * 1000).toISOString();

    service.login('jsmith', 'portcheck-demo-2026').subscribe();

    const req = httpMock.expectOne(`${environment.apiBaseUrl}/api/v1/auth/login`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ username: 'jsmith', password: 'portcheck-demo-2026' });
    req.flush({ token: 'fake-jwt', expiresAt: futureExpiry, role: 'OFFICER' });

    expect(service.isAuthenticated()).toBeTrue();
    expect(service.getToken()).toBe('fake-jwt');
    expect(service.username()).toBe('jsmith');
    expect(service.role()).toBe('OFFICER');
  });

  it('treats an expired session as not authenticated', () => {
    const pastExpiry = new Date(Date.now() - 1000).toISOString();

    service.login('jsmith', 'portcheck-demo-2026').subscribe();
    httpMock.expectOne(`${environment.apiBaseUrl}/api/v1/auth/login`).flush({
      token: 'fake-jwt',
      expiresAt: pastExpiry,
      role: 'OFFICER',
    });

    expect(service.isAuthenticated()).toBeFalse();
    expect(service.getToken()).toBeNull();
  });

  it('clears the session on logout', () => {
    const futureExpiry = new Date(Date.now() + 60 * 60 * 1000).toISOString();
    service.login('mgarcia', 'portcheck-demo-2026').subscribe();
    httpMock.expectOne(`${environment.apiBaseUrl}/api/v1/auth/login`).flush({
      token: 'fake-jwt',
      expiresAt: futureExpiry,
      role: 'SUPERVISOR',
    });

    service.logout();

    expect(service.isAuthenticated()).toBeFalse();
    expect(service.username()).toBeNull();
  });
});

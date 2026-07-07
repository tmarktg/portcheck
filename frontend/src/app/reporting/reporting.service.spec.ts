import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { ReportingService } from './reporting.service';
import { environment } from '../../environments/environment';

describe('ReportingService', () => {
  let service: ReportingService;
  let httpMock: HttpTestingController;

  const baseUrl = `${environment.apiBaseUrl}/api/v1/reports`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ReportingService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('GETs the throughput report', () => {
    service.getThroughputReport().subscribe();

    const req = httpMock.expectOne(`${baseUrl}/throughput`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });
});

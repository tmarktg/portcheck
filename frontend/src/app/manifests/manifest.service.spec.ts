import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { ManifestService } from './manifest.service';
import { environment } from '../../environments/environment';
import { ManifestDetailResponse, ManifestFilingRequest } from '../core/models/manifest.model';

describe('ManifestService', () => {
  let service: ManifestService;
  let httpMock: HttpTestingController;

  const baseUrl = `${environment.apiBaseUrl}/api/v1/manifests`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ManifestService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('sends status/portCode/page/size/sort as query params', () => {
    service.list({ status: 'FLAGGED', portCode: '2704', page: 1, size: 20, sort: 'createdAt,desc' }).subscribe();

    const req = httpMock.expectOne(
      (r) => r.url === baseUrl && r.params.get('status') === 'FLAGGED' && r.params.get('portCode') === '2704',
    );
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('page')).toBe('1');
    expect(req.request.params.get('size')).toBe('20');
    expect(req.request.params.get('sort')).toBe('createdAt,desc');
    req.flush({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 20, first: true, last: true });
  });

  it('omits filter params entirely when not provided', () => {
    service.list().subscribe();

    const req = httpMock.expectOne(baseUrl);
    expect(req.request.params.keys().length).toBe(0);
    req.flush({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 20, first: true, last: true });
  });

  it('fetches a manifest by entry number', () => {
    const detail: Partial<ManifestDetailResponse> = { entryNumber: 'E-2026-000004', status: 'FLAGGED' };

    service.getByEntryNumber('E-2026-000004').subscribe((result) => {
      expect(result).toEqual(detail as ManifestDetailResponse);
    });

    const req = httpMock.expectOne(`${baseUrl}/E-2026-000004`);
    expect(req.request.method).toBe('GET');
    req.flush(detail);
  });

  it('POSTs the filing request body as-is', () => {
    const request: ManifestFilingRequest = {
      importerEin: '98-7654321',
      portCode: '2704',
      arrivalDate: '2026-07-06',
      lineItems: [
        { htsCode: '8517.12.00', description: 'Cellular phones', quantity: 200, declaredValue: 116000, countryOfOrigin: 'CN' },
      ],
    };

    service.file(request).subscribe();

    const req = httpMock.expectOne(baseUrl);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(request);
    req.flush({});
  });

  it('POSTs a decision to the entry-scoped decisions endpoint', () => {
    service.recordDecision('E-2026-000004', { decision: 'CLEAR', justification: 'ok' }).subscribe();

    const req = httpMock.expectOne(`${baseUrl}/E-2026-000004/decisions`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ decision: 'CLEAR', justification: 'ok' });
    req.flush({});
  });
});

import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { DashboardService } from './dashboard.service';
import { environment } from '../../environments/environment';
import { ManifestSummaryResponse } from '../core/models/manifest.model';
import { ThroughputReportRow } from '../core/models/reporting.model';
import { Page } from '../core/models/page.model';

describe('DashboardService', () => {
  let service: DashboardService;
  let httpMock: HttpTestingController;

  const manifestsUrl = `${environment.apiBaseUrl}/api/v1/manifests`;
  const throughputUrl = `${environment.apiBaseUrl}/api/v1/reports/throughput`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(DashboardService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('combines status counts (from the manifest list) with the real throughput report, summed across ports per week', (done) => {
    const manifestPage: Page<ManifestSummaryResponse> = {
      content: [
        { entryNumber: 'E-1', importerName: 'A', portCode: '2704', arrivalDate: '2026-06-01', declaredValue: 1, status: 'FLAGGED', createdAt: '2026-06-01T00:00:00Z' },
        { entryNumber: 'E-2', importerName: 'B', portCode: '2704', arrivalDate: '2026-06-01', declaredValue: 1, status: 'CLEARED', createdAt: '2026-06-01T00:00:00Z' },
        { entryNumber: 'E-3', importerName: 'C', portCode: '1601', arrivalDate: '2026-06-01', declaredValue: 1, status: 'CLEARED', createdAt: '2026-06-01T00:00:00Z' },
      ],
      totalElements: 3,
      totalPages: 1,
      number: 0,
      size: 100,
      first: true,
      last: true,
    };

    const throughputReport: ThroughputReportRow[] = [
      { portCode: '2704', weekStart: '2026-06-01', manifestsProcessed: 2, avgTimeToDecisionHours: 1, flagResolutionRate: 1, portAvgTimeToDecisionHours: 1 },
      { portCode: '1601', weekStart: '2026-06-01', manifestsProcessed: 1, avgTimeToDecisionHours: null, flagResolutionRate: null, portAvgTimeToDecisionHours: null },
    ];

    service.getStats(100).subscribe((stats) => {
      expect(stats.statusCounts).toEqual({ FLAGGED: 1, CLEARED: 2 });
      expect(stats.throughput).toEqual([{ date: '2026-06-01', count: 3 }]);
      done();
    });

    httpMock.expectOne((r) => r.url === manifestsUrl).flush(manifestPage);
    httpMock.expectOne(throughputUrl).flush(throughputReport);
  });
});

import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, map } from 'rxjs';
import { ManifestService } from '../manifests/manifest.service';
import { ReportingService } from '../reporting/reporting.service';
import { ManifestStatus } from '../core/models/enums';

export interface ThroughputPoint {
  date: string;
  count: number;
}

export interface DashboardStats {
  statusCounts: Partial<Record<ManifestStatus, number>>;
  throughput: ThroughputPoint[];
}

/**
 * Status counts still come from a sample of the manifest list — F5's report
 * is grouped by port/week, not status, so there's nothing to swap there.
 * The throughput series comes from the real GET /api/v1/reports/throughput
 * (F5, added Phase 6), replacing the Phase 5 client-side-derived stand-in:
 * summed across ports per week, since the underlying report is per-port.
 */
@Injectable({ providedIn: 'root' })
export class DashboardService {
  private readonly manifestService = inject(ManifestService);
  private readonly reportingService = inject(ReportingService);

  getStats(sampleSize = 100): Observable<DashboardStats> {
    return forkJoin({
      manifestPage: this.manifestService.list({ size: sampleSize, sort: 'createdAt,desc' }),
      throughputReport: this.reportingService.getThroughputReport(),
    }).pipe(
      map(({ manifestPage, throughputReport }) => {
        const statusCounts: Partial<Record<ManifestStatus, number>> = {};
        for (const manifest of manifestPage.content) {
          statusCounts[manifest.status] = (statusCounts[manifest.status] ?? 0) + 1;
        }

        const countsByWeek = new Map<string, number>();
        for (const row of throughputReport) {
          countsByWeek.set(row.weekStart, (countsByWeek.get(row.weekStart) ?? 0) + row.manifestsProcessed);
        }
        const throughput = Array.from(countsByWeek.entries())
          .map(([date, count]) => ({ date, count }))
          .sort((a, b) => a.date.localeCompare(b.date));

        return { statusCounts, throughput };
      }),
    );
  }
}

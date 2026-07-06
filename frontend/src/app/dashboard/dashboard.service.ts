import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ManifestService } from '../manifests/manifest.service';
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
 * Derives dashboard stats client-side from the existing manifest list
 * endpoint. The real aggregate reporting endpoint (window functions, F5) is
 * Phase 6 work — Project.md's own phase ordering puts this dashboard (F6)
 * before that. This is a working chart now, not a placeholder for one later.
 */
@Injectable({ providedIn: 'root' })
export class DashboardService {
  private readonly manifestService = inject(ManifestService);


  getStats(sampleSize = 100): Observable<DashboardStats> {
    return this.manifestService.list({ size: sampleSize, sort: 'createdAt,desc' }).pipe(
      map((page) => {
        const statusCounts: Partial<Record<ManifestStatus, number>> = {};
        const countsByDate = new Map<string, number>();

        for (const manifest of page.content) {
          statusCounts[manifest.status] = (statusCounts[manifest.status] ?? 0) + 1;

          const date = manifest.createdAt.slice(0, 10); // yyyy-MM-dd
          countsByDate.set(date, (countsByDate.get(date) ?? 0) + 1);
        }

        const throughput = Array.from(countsByDate.entries())
          .map(([date, count]) => ({ date, count }))
          .sort((a, b) => a.date.localeCompare(b.date));

        return { statusCounts, throughput };
      }),
    );
  }
}

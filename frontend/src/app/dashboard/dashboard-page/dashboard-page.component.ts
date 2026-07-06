import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { forkJoin } from 'rxjs';
import { DashboardService } from '../dashboard.service';
import { QueueService } from '../../queue/queue.service';
import { StatusChartComponent } from '../status-chart/status-chart.component';
import { ManifestTableComponent } from '../../manifests/manifest-table/manifest-table.component';
import { ManifestTableRow } from '../../manifests/manifest-table/manifest-table-row.model';
import { ManifestStatus } from '../../core/models/enums';

@Component({
  selector: 'app-dashboard-page',
  standalone: true,
  imports: [CommonModule, MatCardModule, StatusChartComponent, ManifestTableComponent],
  templateUrl: './dashboard-page.component.html',
  styleUrl: './dashboard-page.component.scss',
})
export class DashboardPageComponent implements OnInit {
  private readonly dashboardService = inject(DashboardService);
  private readonly queueService = inject(QueueService);

  readonly statusCounts = signal<Partial<Record<ManifestStatus, number>>>({});
  readonly throughputLabels = signal<string[]>([]);
  readonly throughputData = signal<number[]>([]);
  readonly queueRows = signal<ManifestTableRow[]>([]);
  readonly loading = signal(true);

  ngOnInit(): void {
    forkJoin({
      stats: this.dashboardService.getStats(),
      queue: this.queueService.getQueue(5),
    }).subscribe(({ stats, queue }) => {
      this.statusCounts.set(stats.statusCounts);
      this.throughputLabels.set(stats.throughput.map((p) => p.date));
      this.throughputData.set(stats.throughput.map((p) => p.count));
      this.queueRows.set(queue.content);
      this.loading.set(false);
    });
  }

  get statusEntries(): { status: string; count: number }[] {
    return Object.entries(this.statusCounts()).map(([status, count]) => ({ status, count: count ?? 0 }));
  }
}

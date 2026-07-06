import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { PageEvent } from '@angular/material/paginator';
import { Sort } from '@angular/material/sort';
import { ManifestService } from '../manifest.service';
import { ManifestStatus } from '../../core/models/enums';
import { ManifestTableComponent } from '../manifest-table/manifest-table.component';
import { ManifestTableRow } from '../manifest-table/manifest-table-row.model';

const MANIFEST_STATUSES: ManifestStatus[] = ['FILED', 'SCREENING', 'FLAGGED', 'CLEARED', 'HELD', 'RELEASED'];

@Component({
  selector: 'app-manifest-list-page',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    ManifestTableComponent,
  ],
  templateUrl: './manifest-list-page.component.html',
  styleUrl: './manifest-list-page.component.scss',
})
export class ManifestListPageComponent implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly manifestService = inject(ManifestService);

  readonly statuses = MANIFEST_STATUSES;

  readonly filterForm = this.formBuilder.group({
    status: [''],
    portCode: [''],
  });

  readonly rows = signal<ManifestTableRow[]>([]);
  readonly totalElements = signal(0);
  readonly loading = signal(false);

  private pageIndex = 0;
  private pageSize = 20;
  private sortParam = '';

  ngOnInit(): void {
    this.load();
  }

  applyFilters(): void {
    this.pageIndex = 0;
    this.load();
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex = event.pageIndex;
    this.pageSize = event.pageSize;
    this.load();
  }

  onSortChange(sort: Sort): void {
    this.sortParam = sort.direction ? `${sort.active},${sort.direction}` : '';
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    const { status, portCode } = this.filterForm.getRawValue();
    this.manifestService
      .list({
        status: (status || undefined) as ManifestStatus | undefined,
        portCode: portCode || undefined,
        page: this.pageIndex,
        size: this.pageSize,
        sort: this.sortParam || undefined,
      })
      .subscribe({
        next: (page) => {
          this.rows.set(page.content);
          this.totalElements.set(page.totalElements);
          this.loading.set(false);
        },
        error: () => this.loading.set(false),
      });
  }
}

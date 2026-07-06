import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSortModule, Sort } from '@angular/material/sort';
import { MatChipsModule } from '@angular/material/chips';
import { ManifestTableRow } from './manifest-table-row.model';

const BASE_COLUMNS = ['entryNumber', 'importerName', 'portCode', 'arrivalDate', 'declaredValue'];

@Component({
  selector: 'app-manifest-table',
  standalone: true,
  imports: [CommonModule, RouterLink, MatTableModule, MatPaginatorModule, MatSortModule, MatChipsModule],
  templateUrl: './manifest-table.component.html',
  styleUrl: './manifest-table.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ManifestTableComponent {
  readonly rows = input<ManifestTableRow[]>([]);
  readonly showStatusColumn = input(true);
  readonly showSeverityColumn = input(false);
  readonly showPaginator = input(false);
  readonly totalElements = input(0);
  readonly pageSize = input(20);
  readonly pageIndex = input(0);

  readonly pageChange = output<PageEvent>();
  readonly sortChange = output<Sort>();

  get displayedColumns(): string[] {
    const columns = [...BASE_COLUMNS];
    if (this.showStatusColumn()) {
      columns.push('status');
    }
    if (this.showSeverityColumn()) {
      columns.push('severity');
    }
    return columns;
  }

  onPage(event: PageEvent): void {
    this.pageChange.emit(event);
  }

  onSort(sort: Sort): void {
    this.sortChange.emit(sort);
  }
}

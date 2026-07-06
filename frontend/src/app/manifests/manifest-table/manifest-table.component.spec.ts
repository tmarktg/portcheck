import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { PageEvent } from '@angular/material/paginator';
import { Sort } from '@angular/material/sort';
import { ManifestTableComponent } from './manifest-table.component';
import { ManifestTableRow } from './manifest-table-row.model';

describe('ManifestTableComponent (queue table)', () => {
  let fixture: ComponentFixture<ManifestTableComponent>;
  let component: ManifestTableComponent;

  const queueRows: ManifestTableRow[] = [
    {
      entryNumber: 'E-2026-000002',
      importerName: 'Pacific Rim Trading Ltd.',
      portCode: '2704',
      arrivalDate: '2026-06-25',
      declaredValue: 128500,
      createdAt: '2026-06-25T00:00:00Z',
      highestSeverity: 'HIGH',
      unresolvedFlagCount: 2,
    },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ManifestTableComponent, NoopAnimationsModule],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(ManifestTableComponent);
    component = fixture.componentInstance;
  });

  it('renders a row per queue item with its severity and unresolved count', () => {
    fixture.componentRef.setInput('rows', queueRows);
    fixture.componentRef.setInput('showStatusColumn', false);
    fixture.componentRef.setInput('showSeverityColumn', true);
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('E-2026-000002');
    expect(text).toContain('Pacific Rim Trading Ltd.');
    expect(text).toContain('HIGH');
    expect(text).toContain('2');
  });

  it('shows a "no data" row when empty', () => {
    fixture.componentRef.setInput('rows', []);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('No manifests found.');
  });

  it('emits pageChange when the paginator fires', () => {
    fixture.componentRef.setInput('rows', queueRows);
    fixture.componentRef.setInput('showPaginator', true);
    fixture.componentRef.setInput('totalElements', 50);
    fixture.detectChanges();

    let emitted: PageEvent | undefined;
    component.pageChange.subscribe((event) => (emitted = event));

    const pageEvent: PageEvent = { pageIndex: 1, pageSize: 20, length: 50 };
    component.onPage(pageEvent);

    expect(emitted).toEqual(pageEvent);
  });

  it('emits sortChange when the table header sort fires', () => {
    fixture.componentRef.setInput('rows', queueRows);
    fixture.detectChanges();

    let emitted: Sort | undefined;
    component.sortChange.subscribe((event) => (emitted = event));

    const sort: Sort = { active: 'declaredValue', direction: 'desc' };
    component.onSort(sort);

    expect(emitted).toEqual(sort);
  });
});

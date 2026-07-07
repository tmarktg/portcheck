import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ThroughputReportRow } from '../core/models/reporting.model';

@Injectable({ providedIn: 'root' })
export class ReportingService {
  private readonly http = inject(HttpClient);

  private readonly baseUrl = `${environment.apiBaseUrl}/api/v1/reports`;

  getThroughputReport(): Observable<ThroughputReportRow[]> {
    return this.http.get<ThroughputReportRow[]>(`${this.baseUrl}/throughput`);
  }
}

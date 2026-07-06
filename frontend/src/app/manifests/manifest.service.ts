import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ManifestStatus } from '../core/models/enums';
import {
  DecisionRequest,
  ManifestDetailResponse,
  ManifestFilingRequest,
  ManifestSummaryResponse,
} from '../core/models/manifest.model';
import { Page } from '../core/models/page.model';

export interface ManifestListParams {
  status?: ManifestStatus;
  portCode?: string;
  page?: number;
  size?: number;
  sort?: string;
}

@Injectable({ providedIn: 'root' })
export class ManifestService {
  private readonly http = inject(HttpClient);

  private readonly baseUrl = `${environment.apiBaseUrl}/api/v1/manifests`;

  list(params: ManifestListParams = {}): Observable<Page<ManifestSummaryResponse>> {
    let httpParams = new HttpParams();
    if (params.status) {
      httpParams = httpParams.set('status', params.status);
    }
    if (params.portCode) {
      httpParams = httpParams.set('portCode', params.portCode);
    }
    if (params.page !== undefined) {
      httpParams = httpParams.set('page', params.page);
    }
    if (params.size !== undefined) {
      httpParams = httpParams.set('size', params.size);
    }
    if (params.sort) {
      httpParams = httpParams.set('sort', params.sort);
    }
    return this.http.get<Page<ManifestSummaryResponse>>(this.baseUrl, { params: httpParams });
  }

  getByEntryNumber(entryNumber: string): Observable<ManifestDetailResponse> {
    return this.http.get<ManifestDetailResponse>(`${this.baseUrl}/${entryNumber}`);
  }

  file(request: ManifestFilingRequest): Observable<ManifestDetailResponse> {
    return this.http.post<ManifestDetailResponse>(this.baseUrl, request);
  }

  recordDecision(entryNumber: string, request: DecisionRequest): Observable<ManifestDetailResponse> {
    return this.http.post<ManifestDetailResponse>(`${this.baseUrl}/${entryNumber}/decisions`, request);
  }
}

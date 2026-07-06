import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Page } from '../core/models/page.model';
import { QueueItemResponse } from '../core/models/manifest.model';

@Injectable({ providedIn: 'root' })
export class QueueService {
  private readonly http = inject(HttpClient);

  private readonly baseUrl = `${environment.apiBaseUrl}/api/v1/queue`;

  getQueue(size = 5): Observable<Page<QueueItemResponse>> {
    const params = new HttpParams().set('size', size);
    return this.http.get<Page<QueueItemResponse>>(this.baseUrl, { params });
  }
}

import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiResponse } from '../models/api-response.model';
import { DashboardStatistics } from '../models/dashboard.model';
import { ApiBaseService } from './api-base.service';

@Injectable({ providedIn: 'root' })
export class DashboardService extends ApiBaseService {
  constructor(private readonly http: HttpClient) {
    super();
  }

  getStatistics(): Observable<DashboardStatistics> {
    return this.http.get<ApiResponse<DashboardStatistics>>(`${this.apiUrl}/dashboard/statistics`).pipe(this.unwrap());
  }
}

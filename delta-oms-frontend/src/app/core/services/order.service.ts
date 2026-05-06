import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { PageResponse } from '../models/api-response.model';
import { CreateOrderRequest, OrderSearchParams, OrderSummary } from '../models/order.model';
import { ApiBaseService } from './api-base.service';

@Injectable({ providedIn: 'root' })
export class OrderService extends ApiBaseService {
  constructor(private readonly http: HttpClient) {
    super();
  }

  searchOrders(params: OrderSearchParams): Observable<PageResponse<OrderSummary>> {
    let httpParams = new HttpParams()
      .set('page', params.page)
      .set('size', params.size)
      .set('sortBy', params.sortBy)
      .set('sortDir', params.sortDir);

    if (params.keyword) {
      httpParams = httpParams.set('keyword', params.keyword);
    }

    if (params.status) {
      httpParams = httpParams.set('status', params.status);
    }

    return this.http.get<PageResponse<OrderSummary>>(`${this.apiUrl}/orders`, { params: httpParams }).pipe(this.handleRawError());
  }

  getOrderById(id: number): Observable<unknown> {
    return this.http.get<unknown>(`${this.apiUrl}/orders/${id}`).pipe(this.handleRawError());
  }

  createOrder(request: CreateOrderRequest): Observable<unknown> {
    return this.http.post<unknown>(`${this.apiUrl}/orders`, request).pipe(this.handleRawError());
  }

  updateOrderStatus(id: number, status: string): Observable<unknown> {
    return this.http.patch<unknown>(`${this.apiUrl}/orders/${id}/status`, { status }).pipe(this.handleRawError());
  }

  cancelOrder(id: number, reason: string): Observable<unknown> {
    return this.http.post<unknown>(`${this.apiUrl}/orders/${id}/cancel`, { reason }).pipe(this.handleRawError());
  }
}

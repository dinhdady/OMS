import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiResponse } from '../models/api-response.model';
import { Customer } from '../models/customer.model';
import { ApiBaseService } from './api-base.service';

@Injectable({ providedIn: 'root' })
export class CustomerService extends ApiBaseService {
  constructor(private readonly http: HttpClient) {
    super();
  }

  getAllCustomers(): Observable<Customer[]> {
    return this.http.get<ApiResponse<Customer[]>>(`${this.apiUrl}/customers`).pipe(this.unwrap());
  }

  searchCustomers(query: string): Observable<Customer[]> {
    return this.http.get<ApiResponse<Customer[]>>(`${this.apiUrl}/customers/search/${encodeURIComponent(query)}`).pipe(this.unwrap());
  }

  createCustomer(customer: Customer): Observable<Customer> {
    return this.http.post<ApiResponse<Customer>>(`${this.apiUrl}/customers`, customer).pipe(this.unwrap());
  }

  updateCustomer(id: number, customer: Customer): Observable<Customer> {
    return this.http.put<ApiResponse<Customer>>(`${this.apiUrl}/customers/${id}`, customer).pipe(this.unwrap());
  }

  deleteCustomer(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.apiUrl}/customers/${id}`).pipe(this.unwrap());
  }
}

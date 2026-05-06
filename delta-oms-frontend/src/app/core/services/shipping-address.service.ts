import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiResponse } from '../models/api-response.model';
import { ShippingAddress } from '../models/shipping-address.model';
import { ApiBaseService } from './api-base.service';

@Injectable({ providedIn: 'root' })
export class ShippingAddressService extends ApiBaseService {
  constructor(private readonly http: HttpClient) {
    super();
  }

  getDefaultShippingAddress(customerId: number): Observable<ShippingAddress> {
    return this.http.get<ApiResponse<ShippingAddress>>(`${this.apiUrl}/shipping-addresses/customer/${customerId}/default`).pipe(this.unwrap());
  }

  getShippingAddressesByCustomer(customerId: number): Observable<ShippingAddress[]> {
    return this.http.get<ApiResponse<ShippingAddress[]>>(`${this.apiUrl}/shipping-addresses/customer/${customerId}`).pipe(this.unwrap());
  }
}

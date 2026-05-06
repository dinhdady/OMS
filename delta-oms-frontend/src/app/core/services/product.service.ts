import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiResponse, PageResponse } from '../models/api-response.model';
import { Product, ProductVariant } from '../models/product.model';
import { ApiBaseService } from './api-base.service';

@Injectable({ providedIn: 'root' })
export class ProductService extends ApiBaseService {
  constructor(private readonly http: HttpClient) {
    super();
  }

  getAllProducts(): Observable<Product[]> {
    return this.http.get<ApiResponse<Product[]>>(`${this.apiUrl}/products`).pipe(this.unwrap());
  }

  createProduct(product: Product): Observable<Product> {
    return this.http.post<ApiResponse<Product>>(`${this.apiUrl}/products`, product).pipe(this.unwrap());
  }

  updateProduct(id: number, product: Product): Observable<Product> {
    return this.http.put<ApiResponse<Product>>(`${this.apiUrl}/products/${id}`, product).pipe(this.unwrap());
  }

  deleteProduct(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.apiUrl}/products/${id}`).pipe(this.unwrap());
  }

  getProductVariants(search = '', size = 100): Observable<PageResponse<ProductVariant>> {
    let params = new HttpParams()
      .set('page', 0)
      .set('size', size)
      .set('sortBy', 'productName')
      .set('sortDir', 'asc');

    if (search) {
      params = params.set('search', search);
    }

    return this.http.get<ApiResponse<PageResponse<ProductVariant>>>(`${this.apiUrl}/product-variants`, { params }).pipe(this.unwrap());
  }
}

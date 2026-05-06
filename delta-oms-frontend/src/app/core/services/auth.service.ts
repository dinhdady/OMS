import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiResponse } from '../models/api-response.model';
import { ApiBaseService } from './api-base.service';

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  userInfo?: {
    username: string;
    role?: string;
  };
}

@Injectable({ providedIn: 'root' })
export class AuthService extends ApiBaseService {
  constructor(private readonly http: HttpClient) {
    super();
  }

  login(request: LoginRequest): Observable<LoginResponse> {
    return this.http.post<ApiResponse<LoginResponse>>(`${this.apiUrl}/auth/login`, request).pipe(this.unwrap());
  }

  logout(refreshToken: string): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.apiUrl}/auth/logout`, { refreshToken }).pipe(this.unwrap());
  }

  refreshToken(refreshToken: string): Observable<LoginResponse> {
    return this.http.post<ApiResponse<LoginResponse>>(`${this.apiUrl}/auth/refresh`, { refreshToken }).pipe(this.unwrap());
  }

  saveTokens(response: LoginResponse): void {
    localStorage.setItem('accessToken', response.accessToken);
    localStorage.setItem('refreshToken', response.refreshToken);
  }

  getAccessToken(): string | null {
    return localStorage.getItem('accessToken');
  }

  getRefreshToken(): string | null {
    return localStorage.getItem('refreshToken');
  }

  clearTokens(): void {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
  }

  isLoggedIn(): boolean {
    return !!this.getAccessToken();
  }
}

import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  intercept(request: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    if (!this.isApiRequest(request.url) || this.isAuthRequest(request.url)) {
      return next.handle(request);
    }

    const accessToken = localStorage.getItem('accessToken');
    if (!accessToken) {
      return next.handle(request);
    }

    return next.handle(
      request.clone({
        setHeaders: {
          Authorization: `Bearer ${accessToken}`
        }
      })
    );
  }

  private isApiRequest(url: string): boolean {
    return url.startsWith('/api') || url.includes('/api/');
  }

  private isAuthRequest(url: string): boolean {
    return url.includes('/api/auth/');
  }
}

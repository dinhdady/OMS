import { HttpErrorResponse } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, catchError, map, throwError } from 'rxjs';
import { ApiResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class ApiBaseService {
  protected readonly apiUrl = '/api';

  protected unwrap<T>(): (source: Observable<ApiResponse<T>>) => Observable<T> {
    return source => source.pipe(
      map(response => {
        if (!response.success) {
          throw new Error(response.message || 'Request failed');
        }

        return response.data;
      }),
      catchError((error: HttpErrorResponse | Error) => throwError(() => this.toError(error)))
    );
  }

  protected handleRawError<T>(): (source: Observable<T>) => Observable<T> {
    return source => source.pipe(
      catchError((error: HttpErrorResponse | Error) => throwError(() => this.toError(error)))
    );
  }

  private toError(error: HttpErrorResponse | Error): Error {
    if (error instanceof HttpErrorResponse) {
      const serverMessage = typeof error.error === 'object' ? error.error?.message : undefined;
      return new Error(serverMessage || error.message || 'Server request failed');
    }

    return error;
  }
}

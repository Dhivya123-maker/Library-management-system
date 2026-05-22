import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { ToastService } from '../services/toast.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const toastService = inject(ToastService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      let message = 'An unexpected error occurred';

      if (error.error?.message) {
        message = error.error.message;
      } else if (error.error?.data && typeof error.error.data === 'object') {
        // Validation errors
        const validationErrors = Object.values(error.error.data).join(', ');
        message = `Validation failed: ${validationErrors}`;
      } else if (error.status === 0) {
        message = 'Cannot connect to server. Please ensure the backend is running.';
      } else if (error.status === 404) {
        message = error.error?.message ?? 'Resource not found';
      } else if (error.status === 409) {
        message = error.error?.message ?? 'Duplicate resource conflict';
      } else if (error.status === 422) {
        message = error.error?.message ?? 'Business rule violation';
      } else if (error.status >= 500) {
        message = 'Server error. Please try again later.';
      }

      toastService.error(message);
      return throwError(() => error);
    })
  );
};

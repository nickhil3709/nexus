import { HttpErrorResponse } from '@angular/common/http';

/**
 * Turns a failed request into text for the user.
 * The backend sends errors as { detail: "...", errors: { fieldName: "..." } },
 * where "errors" is only there when validation failed.
 */
export function toErrorMessage(error: HttpErrorResponse): string {
  // Status 0 means the browser got no readable answer: the backend is down, or CORS blocked it.
  if (error.status === 0) {
    return 'Could not reach the backend. Check that it is running on localhost:8080 and allows requests from localhost:4200 (CORS).';
  }

  const fieldErrors = error.error?.errors;
  if (fieldErrors) {
    return Object.entries(fieldErrors)
      .map(([field, message]) => `${field}: ${message}`)
      .join(', ');
  }

  return error.error?.detail ?? `Something went wrong (HTTP ${error.status}).`;
}

import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  CreatePaymentRequest,
  CreatePaymentResponse,
  Payment,
  PaymentPage,
  StatusChange,
} from './payment.models';

const API_URL = 'http://localhost:8080/api/v1/transactions';

/** The only class that talks to the backend. The pages call it instead of using HTTP themselves. */
@Injectable({ providedIn: 'root' })
export class PaymentService {
  private readonly http = inject(HttpClient);

  create(request: CreatePaymentRequest): Observable<CreatePaymentResponse> {
    return this.http.post<CreatePaymentResponse>(API_URL, request, {
      headers: { 'X-Source-System': 'MOBILE_BANKING' },
    });
  }

  getPage(page: number, size: number): Observable<PaymentPage> {
    return this.http.get<PaymentPage>(API_URL, { params: { page, size } });
  }

  getById(id: string): Observable<Payment> {
    return this.http.get<Payment>(`${API_URL}/${encodeURIComponent(id)}`);
  }

  getHistory(id: string): Observable<StatusChange[]> {
    return this.http.get<StatusChange[]>(`${API_URL}/${encodeURIComponent(id)}/history`);
  }

  retry(id: string): Observable<Payment> {
    return this.http.post<Payment>(`${API_URL}/${encodeURIComponent(id)}/retry`, null);
  }
}

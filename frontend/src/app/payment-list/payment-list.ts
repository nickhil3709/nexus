import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { toErrorMessage } from '../payments/error-message';
import { PaymentFilter, PaymentPage, PaymentStatus } from '../payments/payment.models';
import { PaymentService } from '../payments/payment.service';

const PAGE_SIZE = 20;
const NO_FILTER: PaymentFilter = { status: '', search: '' };

@Component({
  selector: 'app-payment-list',
  imports: [DatePipe, DecimalPipe, ReactiveFormsModule, RouterLink],
  templateUrl: './payment-list.html',
})
export class PaymentList {
  private readonly paymentService = inject(PaymentService);

  protected readonly result = signal<PaymentPage | null>(null);
  protected readonly loading = signal(false);
  protected readonly errorMessage = signal('');

  protected readonly statuses: PaymentStatus[] = [
    'RECEIVED',
    'PROCESSING',
    'COMPLETED',
    'FAILED',
    'RETRY_SCHEDULED',
    'DEAD_LETTERED',
  ];

  protected readonly form = new FormGroup({
    search: new FormControl('', { nonNullable: true }),
    status: new FormControl<PaymentStatus | ''>('', { nonNullable: true }),
  });

  /** The filter in use. It only changes on Search or Clear, not while the user is typing. */
  protected readonly filter = signal<PaymentFilter>(NO_FILTER);

  constructor() {
    this.load(0);
  }

  protected search(): void {
    const { search, status } = this.form.getRawValue();
    this.filter.set({ search: search.trim(), status });
    this.load(0);
  }

  protected clear(): void {
    this.form.reset();
    this.filter.set(NO_FILTER);
    this.load(0);
  }

  /** Loads one page. The backend counts pages from 0. */
  protected load(page: number): void {
    this.loading.set(true);
    this.errorMessage.set('');

    this.paymentService.getPage(page, PAGE_SIZE, this.filter()).subscribe({
      next: (result) => {
        this.result.set(result);
        this.loading.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.errorMessage.set(toErrorMessage(error));
        this.loading.set(false);
      },
    });
  }
}

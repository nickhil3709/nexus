import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { toErrorMessage } from '../payments/error-message';
import { PaymentPage } from '../payments/payment.models';
import { PaymentService } from '../payments/payment.service';

const PAGE_SIZE = 20;

@Component({
  selector: 'app-payment-list',
  imports: [DatePipe, DecimalPipe, RouterLink],
  templateUrl: './payment-list.html',
})
export class PaymentList {
  private readonly paymentService = inject(PaymentService);

  protected readonly result = signal<PaymentPage | null>(null);
  protected readonly loading = signal(false);
  protected readonly errorMessage = signal('');

  constructor() {
    this.load(0);
  }

  /** Loads one page. The backend counts pages from 0. */
  protected load(page: number): void {
    this.loading.set(true);
    this.errorMessage.set('');

    this.paymentService.getPage(page, PAGE_SIZE).subscribe({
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

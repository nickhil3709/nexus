import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { exhaustMap, take, takeWhile, timer } from 'rxjs';
import { toErrorMessage } from '../payments/error-message';
import { Payment, isFinished } from '../payments/payment.models';
import { PaymentService } from '../payments/payment.service';

const POLL_INTERVAL_MS = 1000;
const MAX_POLLS = 60;
@Component({
  selector: 'app-payment-details',
  imports: [DatePipe, DecimalPipe, RouterLink],
  templateUrl: './payment-details.html',
})
export class PaymentDetails {
  private readonly paymentService = inject(PaymentService);

  // The :id part of the address, such as 42 in /payments/42.
  protected readonly id = inject(ActivatedRoute).snapshot.paramMap.get('id')!;

  protected readonly payment = signal<Payment | null>(null);
  protected readonly errorMessage = signal('');
  protected readonly isFinished = isFinished;

  protected readonly polling = signal(true);

  constructor() {
    // The backend processes payments in the background, so ask for the status every second
    // until it is COMPLETED or FAILED.
    timer(0, POLL_INTERVAL_MS)
      .pipe(
        take(MAX_POLLS),
        // On each tick, load the payment. Skip the tick if the last request is still running.
        exhaustMap(() => this.paymentService.getById(this.id)),
        // Stop after a finished payment. "true" means: still pass that last one on.
        takeWhile((payment) => !isFinished(payment.status), true),
        // Stop when the user leaves this page.
        takeUntilDestroyed(),
      )
      .subscribe({
        next: (payment) => this.payment.set(payment),
        error: (error: HttpErrorResponse) => this.errorMessage.set(toErrorMessage(error)),
        complete: () => this.polling.set(false),
      });
  }
}

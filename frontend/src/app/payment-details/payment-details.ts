import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { exhaustMap, take, takeWhile, timer } from 'rxjs';
import { toErrorMessage } from '../payments/error-message';
import { Payment, isFinished } from '../payments/payment.models';
import { PaymentService } from '../payments/payment.service';
import { AuthService } from '../auth/auth.service';

const POLL_INTERVAL_MS = 1000;
const MAX_POLLS = 60;

@Component({
  selector: 'app-payment-details',
  imports: [DatePipe, DecimalPipe, RouterLink],
  templateUrl: './payment-details.html',
})
export class PaymentDetails {
  private readonly paymentService = inject(PaymentService);
  private readonly destroyRef = inject(DestroyRef);

  // The :id part of the address, such as 42 in /payments/42.
  protected readonly id = inject(ActivatedRoute).snapshot.paramMap.get('id')!;

  protected readonly payment = signal<Payment | null>(null);
  protected readonly errorMessage = signal('');
  protected readonly polling = signal(true);
  protected readonly retrying = signal(false);
  protected readonly isFinished = isFinished;
  protected readonly auth = inject(AuthService);
  constructor() {
    this.startPolling();
  }

  protected retry(): void {
    this.retrying.set(true);
    this.errorMessage.set('');
    this.paymentService.retry(this.id).subscribe({
      next: (payment) => {
        this.payment.set(payment);
        this.retrying.set(false);
        this.startPolling();
      },
      error: (error: HttpErrorResponse) => {
        this.errorMessage.set(toErrorMessage(error));
        this.retrying.set(false);
      },
    });
  }

  private startPolling(): void {
    this.polling.set(true);
    timer(0, POLL_INTERVAL_MS)
      .pipe(
        take(MAX_POLLS),
        exhaustMap(() => this.paymentService.getById(this.id)),
        takeWhile((payment) => !isFinished(payment.status), true),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (payment) => this.payment.set(payment),
        error: (error: HttpErrorResponse) => this.errorMessage.set(toErrorMessage(error)),
        complete: () => this.polling.set(false),
      });
  }
}

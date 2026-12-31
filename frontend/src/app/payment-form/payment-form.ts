import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { toErrorMessage } from '../payments/error-message';
import { PaymentService } from '../payments/payment.service';

const NOT_BLANK = /\S/;
// Up to 13 digits, then up to 2 decimals. JavaScript numbers lose cents on much larger amounts.
const AMOUNT = /^\d{1,13}(\.\d{1,2})?$/;

@Component({
  selector: 'app-payment-form',
  imports: [ReactiveFormsModule],
  templateUrl: './payment-form.html',
})
export class PaymentForm {
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly paymentService = inject(PaymentService);
  private readonly router = inject(Router);

  protected readonly submitting = signal(false);
  protected readonly errorMessage = signal('');

  // The same rules as CreateTransactionRequest in the backend. Checking here gives the user
  // quick feedback; the backend still checks again, because anyone can call it directly.
  protected readonly form = this.formBuilder.group({
    // Created once per form, so sending the form again after a lost connection
    // cannot create a second payment: the backend recognises the reference.
    referenceId: [
      crypto.randomUUID() as string,
      [Validators.required, Validators.pattern(NOT_BLANK), Validators.maxLength(100)],
    ],
    sourceAccount: [
      '',
      [Validators.required, Validators.pattern(NOT_BLANK), Validators.maxLength(34)],
    ],
    destinationAccount: [
      '',
      [Validators.required, Validators.pattern(NOT_BLANK), Validators.maxLength(34)],
    ],
    amount: ['', [Validators.required, Validators.pattern(AMOUNT), Validators.min(0.01)]],
    currency: ['INR', Validators.required],
    transactionType: ['NEFT', Validators.required],
  });

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched(); // makes every field show its error
      return;
    }

    this.submitting.set(true);
    this.errorMessage.set('');

    const values = this.form.getRawValue();
    this.paymentService.create({ ...values, amount: Number(values.amount) }).subscribe({
      next: (response) => this.router.navigate(['/payments', response.transactionId]),
      error: (error: HttpErrorResponse) => {
        this.errorMessage.set(toErrorMessage(error));
        this.submitting.set(false);
      },
    });
  }

  /** True when a field should show its error: it is wrong and the user has already visited it. */
  protected showError(field: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[field];
    return control.invalid && control.touched;
  }
}

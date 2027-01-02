// These types mirror the JSON that the backend sends and receives.

/** Matches the backend's TransactionStatus enum. */
export type PaymentStatus = 'RECEIVED' | 'PROCESSING' | 'COMPLETED' | 'FAILED' | 'RETRY_SCHEDULED' | 'DEAD_LETTERED';

/** Matches CreateTransactionRequest: the body of POST /transactions. */
export interface CreatePaymentRequest {
  referenceId: string;
  sourceAccount: string;
  destinationAccount: string;
  amount: number;
  currency: string;
  transactionType: string;
}

/** Matches TransactionResponse: the reply to POST /transactions. */
export interface CreatePaymentResponse {
  transactionId: number;
  status: PaymentStatus;
  message: string;
}

/** Matches TransactionDetails: one payment. */
export interface Payment {
  id: number;
  referenceId: string;
  sourceAccount: string;
  destinationAccount: string;
  amount: number;
  currency: string;
  transactionType: string;
  status: PaymentStatus;
  createdAt: string;
}

/** Matches StatusChangeDetails: one step in a payment's history. */
export interface StatusChange {
  status: PaymentStatus;
  changedAt: string;
}

/** Matches Spring's PagedModel: one page of payments. */
export interface PaymentPage {
  content: Payment[];
  page: {
    size: number;
    number: number;
    totalElements: number;
    totalPages: number;
  };
}

/** What to show in the payment list. An empty value means "no filter". */
export interface PaymentFilter {
  status: PaymentStatus | '';
  search: string;
}

/** True once the backend has finished with a payment and its status will not change again. */
export function isFinished(status: PaymentStatus): boolean {
  return status === 'COMPLETED' || status === 'FAILED' || status === 'DEAD_LETTERED';
}

import { Routes } from '@angular/router';
import { PaymentDetails } from './payment-details/payment-details';
import { PaymentForm } from './payment-form/payment-form';
import { PaymentList } from './payment-list/payment-list';

// Angular uses the first route that matches, so 'payments/new' must come before 'payments/:id'.
export const routes: Routes = [
  { path: '', redirectTo: 'payments', pathMatch: 'full' },
  { path: 'payments', component: PaymentList, title: 'Payments - Nexus' },
  { path: 'payments/new', component: PaymentForm, title: 'New payment - Nexus' },
  { path: 'payments/:id', component: PaymentDetails, title: 'Payment details - Nexus' },
  { path: '**', redirectTo: 'payments' },
];

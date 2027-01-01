import { Routes } from '@angular/router';
import { authGuard } from './auth/auth.guard';
import { Login } from './login/login';
import { PaymentDetails } from './payment-details/payment-details';
import { PaymentForm } from './payment-form/payment-form';
import { PaymentList } from './payment-list/payment-list';

// Angular uses the first route that matches, so 'payments/new' must come before 'payments/:id'.
export const routes: Routes = [
  { path: '', redirectTo: 'payments', pathMatch: 'full' },
  { path: 'login', component: Login, title: 'Log in - Nexus' },
  { path: 'payments', component: PaymentList, canActivate: [authGuard], title: 'Payments - Nexus' },
  {
    path: 'payments/new',
    component: PaymentForm,
    canActivate: [authGuard],
    title: 'New payment - Nexus',
  },
  {
    path: 'payments/:id',
    component: PaymentDetails,
    canActivate: [authGuard],
    title: 'Payment details - Nexus',
  },
  { path: '**', redirectTo: 'payments' },
];

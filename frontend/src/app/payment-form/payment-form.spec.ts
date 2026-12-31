import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { PaymentForm } from './payment-form';

const API_URL = 'http://localhost:8080/api/v1/transactions';

describe('PaymentForm', () => {
  let fixture: ComponentFixture<PaymentForm>;
  let page: HTMLElement;
  let http: HttpTestingController;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(PaymentForm);
    page = fixture.nativeElement;
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  function type(id: string, value: string): void {
    const input = page.querySelector<HTMLInputElement>('#' + id)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  async function submit(): Promise<void> {
    page.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    await fixture.whenStable();
  }

  it('shows errors and sends nothing when the form is empty', async () => {
    await submit();

    expect(page.querySelectorAll('.field-error').length).toBe(3);
    http.expectNone(API_URL);
  });

  it.each(['0', '-5', '1.234', 'abc'])('rejects the amount %s', async (amount) => {
    type('sourceAccount', 'ACC-1');
    type('destinationAccount', 'ACC-2');
    type('amount', amount);
    await submit();

    expect(page.querySelectorAll('.field-error').length).toBe(1);
    http.expectNone(API_URL);
  });

  it('sends the payment and opens its details page', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    type('sourceAccount', 'ACC-1');
    type('destinationAccount', 'ACC-2');
    type('amount', '250.50');
    await submit();

    const request = http.expectOne({ method: 'POST', url: API_URL });
    expect(request.request.headers.get('X-Source-System')).toBe('MOBILE_BANKING');
    expect(request.request.body).toMatchObject({ sourceAccount: 'ACC-1', amount: 250.5 });
    request.flush({ transactionId: 7, status: 'RECEIVED', message: 'Transaction received' });

    expect(navigate).toHaveBeenCalledWith(['/payments', 7]);
  });

  it('shows the message from the backend when the reference is already used', async () => {
    type('sourceAccount', 'ACC-1');
    type('destinationAccount', 'ACC-2');
    type('amount', '10');
    await submit();

    http
      .expectOne(API_URL)
      .flush({ detail: 'Reference ID already used' }, { status: 409, statusText: 'Conflict' });
    await fixture.whenStable();

    expect(page.querySelector('.error')?.textContent).toContain('Reference ID already used');
  });
});

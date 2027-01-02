import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { PaymentStatus } from '../payments/payment.models';
import { PaymentDetails } from './payment-details';

const URL = 'http://localhost:8080/api/v1/transactions/7';

describe('PaymentDetails', () => {
  let fixture: ComponentFixture<PaymentDetails>;
  let http: HttpTestingController;

  beforeEach(() => {
    vi.useFakeTimers(); // lets the tests skip ahead instead of really waiting
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: '7' }) } },
        },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(PaymentDetails);
    vi.advanceTimersByTime(0);
  });

  afterEach(() => {
    http.verify();
    vi.useRealTimers();
  });

  function replyWith(status: PaymentStatus): void {
    http.expectOne(URL).flush({
      id: 7,
      referenceId: 'ref-7',
      sourceAccount: 'ACC-1',
      destinationAccount: 'ACC-2',
      amount: 250.5,
      currency: 'INR',
      transactionType: 'TRANSFER',
      status,
      createdAt: '2026-12-31T04:00:00Z',
    });
    http.expectOne(`${URL}/history`).flush([{ status, changedAt: '2026-12-31T04:00:00Z' }]);
    fixture.detectChanges();
  }

  function shownStatus(): string | null | undefined {
    return fixture.nativeElement.querySelector('.status')?.textContent;
  }

  it('asks again every second until the payment is finished', () => {
    replyWith('RECEIVED');
    expect(shownStatus()).toBe('RECEIVED');

    vi.advanceTimersByTime(1000);
    replyWith('COMPLETED');
    expect(shownStatus()).toBe('COMPLETED');

    vi.advanceTimersByTime(5000);
    http.expectNone(URL);
  });

  it('stops asking when the user leaves the page', () => {
    replyWith('PROCESSING');
    fixture.destroy();

    vi.advanceTimersByTime(5000);
    http.expectNone(URL);
  });

  it('shows the message from the backend when the payment does not exist', () => {
    http
      .expectOne(URL)
      .flush({ detail: 'Transaction not found' }, { status: 404, statusText: 'Not Found' });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.error').textContent).toContain(
      'Transaction not found',
    );
  });
});

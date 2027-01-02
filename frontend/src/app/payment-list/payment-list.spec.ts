import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { PaymentList } from './payment-list';

describe('PaymentList', () => {
  let fixture: ComponentFixture<PaymentList>;
  let page: HTMLElement;
  let http: HttpTestingController;

  /** Answers the one waiting request with an empty page, and returns its address. */
  async function answer(totalElements = 0): Promise<string> {
    const call = http.expectOne((request) => request.url.endsWith('/transactions'));
    call.flush({
      content: [],
      page: { size: 20, number: 0, totalElements, totalPages: Math.ceil(totalElements / 20) },
    });
    await fixture.whenStable();
    return call.request.urlWithParams.split('?')[1];
  }

  function button(text: string): HTMLButtonElement {
    return [...page.querySelectorAll('button')].find((b) => b.textContent?.trim() === text)!;
  }

  function fill(id: string, value: string, event: string): void {
    const field = page.querySelector<HTMLInputElement | HTMLSelectElement>('#' + id)!;
    field.value = value;
    field.dispatchEvent(new Event(event));
  }

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(PaymentList);
    page = fixture.nativeElement;
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  it('loads every payment at first', async () => {
    expect(await answer()).toBe('page=0&size=20');
    expect(page.textContent).toContain('No payments yet');
  });

  it('sends the filter, and keeps it on the next page', async () => {
    await answer();
    fill('search', ' 0000 ', 'input');
    fill('status', 'DEAD_LETTERED', 'change');
    button('Search').click();
    expect(await answer(40)).toBe('page=0&size=20&status=DEAD_LETTERED&search=0000');

    fill('search', 'half-typed', 'input');
    button('Next').click();
    expect(await answer()).toBe('page=1&size=20&status=DEAD_LETTERED&search=0000');
    expect(page.textContent).toContain('No payments match your search');
  });

  it('shows everything again after Clear', async () => {
    await answer();
    fill('search', '0000', 'input');
    button('Search').click();
    await answer();
    button('Clear').click();
    expect(await answer()).toBe('page=0&size=20');
  });
});

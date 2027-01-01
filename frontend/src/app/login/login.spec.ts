import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { authInterceptor } from '../auth/auth.interceptor';
import { AuthService, LOGIN_URL } from '../auth/auth.service';
import { PaymentService } from '../payments/payment.service';
import { Login } from './login';

function fakeToken(role: string): string {
  const claims = { sub: 'nick', role, exp: Math.floor(Date.now() / 1000) + 3600 };
  return `header.${btoa(JSON.stringify(claims))}.signature`;
}

describe('Login', () => {
  let fixture: ComponentFixture<Login>;
  let http: HttpTestingController;
  let auth: AuthService;

  beforeEach(async () => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
    fixture = TestBed.createComponent(Login);
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  async function logIn(): Promise<void> {
    for (const id of ['username', 'password']) {
      const input = fixture.nativeElement.querySelector('#' + id);
      input.value = 'x';
      input.dispatchEvent(new Event('input'));
    }
    fixture.nativeElement.querySelector('button').click();
    await fixture.whenStable();
  }

  it('remembers the token, sends it, and logs out on a 401', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    await logIn();
    const token = fakeToken('OPERATOR');
    http.expectOne(LOGIN_URL).flush({ token });

    expect(navigate).toHaveBeenCalledWith(['/payments']);
    expect(auth.isLoggedIn()).toBe(true);
    expect(auth.isOperator()).toBe(true);

    TestBed.inject(PaymentService)
      .getById('1')
      .subscribe({ error: () => {} });
    const request = http.expectOne((r) => r.url.endsWith('/transactions/1'));
    expect(request.request.headers.get('Authorization')).toBe(`Bearer ${token}`);
    request.flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(auth.isLoggedIn()).toBe(false);
    expect(navigate).toHaveBeenLastCalledWith(['/login']);
  });

  it('shows the message from the backend when the password is wrong', async () => {
    await logIn();
    http
      .expectOne(LOGIN_URL)
      .flush({ detail: 'Wrong username or password' }, { status: 401, statusText: 'Unauthorized' });
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('Wrong username or password');
    expect(auth.isLoggedIn()).toBe(false);
  });
});

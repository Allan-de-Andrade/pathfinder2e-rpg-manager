import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { OAuthService } from 'angular-oauth2-oidc';
import { firstValueFrom, Observable } from 'rxjs';
import { TokenService } from './token/token-service';
import { User } from '../components/login/User';

const oAuthConfiguration = {
  issuer: "https://accounts.google.com",
  redirectUri: window.location.origin,
  clientId: '711221823737-p3inlo84i21q73gj0gqo0ihfnii277ug.apps.googleusercontent.com',
  scope: 'openid profile email',
  strictDiscoveryDocumentValidation: false,
}
@Injectable({
  providedIn: 'root',
})
export class Authentication {
  private readonly googleLoginPendingKey = 'google-login-pending';
  private googleLoginInProgress = false;
  private readonly oauthReady: Promise<void>;
  
  user_url = "http://localhost:8080/api/user"
  auth_url='http://localhost:8080/api/auth'

  http = inject(HttpClient)
  tokenService = inject(TokenService)
  constructor(private oauthService: OAuthService) {
    this.oauthReady = this.configure();
  }

  private configure(): Promise<void> {
    this.oauthService.configure(oAuthConfiguration);
    const ready = this.oauthService.loadDiscoveryDocumentAndTryLogin().then(async () => {
      if (this.hasPendingGoogleLogin() && this.oauthService.hasValidIdToken()) {
        await this.sendGoogleToken();
      }
    });
    return ready;
  }

  /** Wait until an OAuth callback has been exchanged for the app's own token. */
  async initialize(): Promise<void> {
    await this.oauthReady;
  }
  
  register(user: User) {
    return this.http.post(this.user_url + "/register", user);
  }
  loginBasic(user: User): Observable<{ access_token: string }> {
    return this.http.post<{ access_token: string }>(this.auth_url + "/login", user, { withCredentials: true });
  }
  loginGoogle() {
    sessionStorage.setItem(this.googleLoginPendingKey, 'true');
    this.oauthService.initCodeFlow();
  }

  logout() {
    this.oauthService.logOut();
  }

  public async sendGoogleToken(): Promise<void> {
    if (this.googleLoginInProgress || !this.hasPendingGoogleLogin()) {
      return
    }

    const idToken = this.oauthService.getIdToken();
    if (!idToken) {
      return
    }

    this.googleLoginInProgress = true;
    try {
      const response = await firstValueFrom(this.http
      .post<{ access_token: string }>(
        `${this.auth_url}/google-login`,
        { idToken },
        {withCredentials:true}
      ));
      if (!response?.access_token) {
        throw new Error('A resposta do login Google não contém access_token.');
      }

      this.tokenService.set(response.access_token);
      this.clearPendingGoogleLogin();
      this.oauthService.logOut(true);
    } catch (error) {
      this.clearPendingGoogleLogin();
      console.error('Google login failed', error);
      alert('Erro ao fazer login com Google');
    } finally {
      this.googleLoginInProgress = false;
    }
  }
  
  get isLoggedIn(): boolean {
    return this.tokenService.get() !== null;
  }

  get userProfile() {
    return this.oauthService.getIdentityClaims();
  }

  private hasPendingGoogleLogin(): boolean {
    return sessionStorage.getItem(this.googleLoginPendingKey) === 'true';
  }

  private clearPendingGoogleLogin(): void {
    this.googleLoginInProgress = false;
    sessionStorage.removeItem(this.googleLoginPendingKey);
  }
}

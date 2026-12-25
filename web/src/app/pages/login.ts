import { Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { ApiService } from '../core/api.service';
import { LoginAnswer } from '../core/models';
import { SessionService } from '../core/session.service';

@Component({
  selector: 'app-login',
  template: `
    <div class="stage">
      <form class="card login" (submit)="submit($event)">
        <div class="brand">
          <svg viewBox="0 0 28 28" width="32" height="32" aria-hidden="true">
            <path d="M3 9V5a2 2 0 0 1 2-2h4M19 3h4a2 2 0 0 1 2 2v4M25 19v4a2 2 0 0 1-2 2h-4M9 25H5a2 2 0 0 1-2-2v-4" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            <circle cx="14" cy="14" r="5" fill="var(--free)"/>
          </svg>
          <h1>RestoVision</h1>
        </div>
        <p class="muted">La salle en direct, vue par vos caméras.</p>
        @if (!choosing()) {
          <label>Email
            <input type="email" autocomplete="username" [value]="email()" (input)="email.set(value($event))" required>
          </label>
          <label>Mot de passe
            <input type="password" autocomplete="current-password" [value]="password()" (input)="password.set(value($event))" required>
          </label>
        } @else {
          <p>Votre mot de passe est provisoire. Choisissez le vôtre, d’au moins {{ minLength }} caractères.</p>
          <input class="account" type="email" autocomplete="username" [value]="email()" readonly aria-label="Email">
          <label>Nouveau mot de passe
            <input type="password" autocomplete="new-password" [attr.minlength]="minLength" [value]="chosen()" (input)="chosen.set(value($event))" required>
          </label>
          <label>Le même, encore une fois
            <input type="password" autocomplete="new-password" [value]="repeated()" (input)="repeated.set(value($event))" required>
          </label>
        }
        @if (error()) { <p class="error" role="alert">{{ error() }}</p> }
        <button class="primary" type="submit" [disabled]="loading()">{{ choosing() ? 'Enregistrer et entrer' : 'Se connecter' }}</button>
        @if (demo() && !choosing()) { <p class="faint small">Compte de démonstration : demo&#64;restovision.local / demo1234</p> }
      </form>
    </div>
  `,
  styles: `
    .stage { min-height: 100vh; display: grid; place-items: center; padding: 16px; }
    .login { width: 100%; max-width: 380px; display: grid; gap: 14px; padding: 28px; }
    .brand { display: flex; align-items: center; gap: 12px; }
    label { display: grid; gap: 8px; font-weight: 500; }
    .account { color: var(--muted); }
    button { height: 40px; margin-top: 4px; }
  `,
})
export class LoginPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly sessions = inject(SessionService);
  private readonly router = inject(Router);

  readonly minLength = 12;
  readonly email = signal('');
  readonly password = signal('');
  /** Vrai quand le mot de passe saisi était provisoire : il faut en choisir un avant d'entrer. */
  readonly choosing = signal(false);
  readonly chosen = signal('');
  readonly repeated = signal('');
  /** Le compte de démonstration n'est proposé que par un serveur qui l'a. */
  readonly demo = signal(false);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.api.loginOptions().subscribe({
      next: (options) => {
        this.demo.set(options.demo);
        if (options.demo && !this.email()) this.email.set('demo@restovision.local');
      },
      error: () => undefined, // sans réponse, on ne propose rien
    });
  }

  value(event: Event): string {
    return (event.target as HTMLInputElement).value;
  }

  submit(event: Event): void {
    event.preventDefault();
    if (this.choosing() && this.chosen() !== this.repeated()) {
      this.error.set('Les deux mots de passe sont différents.');
      return;
    }
    this.loading.set(true);
    this.error.set(null);
    const request = this.choosing()
      ? this.api.changePassword(this.email(), this.password(), this.chosen())
      : this.api.login(this.email(), this.password());
    request.subscribe({
      next: (answer) => this.enter(answer),
      error: (response) => {
        this.loading.set(false);
        this.error.set(
          response.status === 401 ? 'Email ou mot de passe incorrect.'
            : response.status === 400 && this.choosing() ? response.error?.message || 'Ce mot de passe est refusé.'
              : 'Backend injoignable.',
        );
      },
    });
  }

  private enter(answer: LoginAnswer): void {
    const { token, restaurantCode, restaurantName, role } = answer;
    if (!token) {
      this.loading.set(false);
      this.choosing.set(true);
      return;
    }
    this.sessions.set({ token, restaurantCode, restaurantName, role });
    void this.router.navigateByUrl('/salle');
  }
}

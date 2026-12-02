import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Observable, catchError, map, of, shareReplay, tap } from 'rxjs';
import { API_URL } from './config';

/** Fonctions hors de l'offre pilote « Zéro table oubliée », coupées par défaut côté serveur. */
export interface Features {
  exit: boolean;
  roadmap: boolean;
  stock: boolean;
  waste: boolean;
  forecast: boolean;
  hygiene: boolean;
}

const NONE: Features = { exit: false, roadmap: false, stock: false, waste: false, forecast: false, hygiene: false };

/** Les fonctions activées, lues une fois par session. */
@Injectable({ providedIn: 'root' })
export class FeaturesService {
  private readonly http = inject(HttpClient);
  private request: Observable<Features> | null = null;
  /** Tout est coupé tant que la réponse n'est pas arrivée : on ne montre jamais un écran masqué par erreur. */
  readonly current = signal<Features>(NONE);

  load(): Observable<Features> {
    this.request ??= this.http.get<Features>(`${API_URL}/features`).pipe(
      catchError(() => of(NONE)),
      tap((features) => this.current.set(features)),
      shareReplay(1),
    );
    return this.request;
  }

  /** À la déconnexion : la session suivante relit les fonctions. */
  reset(): void {
    this.request = null;
    this.current.set(NONE);
  }
}

/** Garde de route : l'écran d'une fonction coupée renvoie vers la salle. */
export function featureGuard(name: keyof Features): CanActivateFn {
  return () => {
    const router = inject(Router);
    return inject(FeaturesService).load().pipe(map((features) => (features[name] ? true : router.parseUrl('/salle'))));
  };
}

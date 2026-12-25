import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { PilotPeriod, PilotReport, formatWait } from '../core/models';

interface Line {
  label: string;
  value: (period: PilotPeriod) => string;
  /** Vrai quand la baisse est une bonne nouvelle : la flèche se colore. */
  lowerIsBetter?: (period: PilotPeriod) => number | null;
}

/** Bilan du pilote : l'attente pendant la mesure (sans alertes) comparée à l'attente avec les alertes. */
@Component({
  selector: 'app-pilot-report',
  imports: [RouterLink],
  template: `
    <div class="page-head">
      <div>
        <h1>Bilan du pilote</h1>
        <p>Avant : la mesure, sans alertes. Après : les alertes actives. Par table et par service, jamais par salarié.</p>
      </div>
      @if (report()) { <button class="primary" (click)="download()" [disabled]="downloading()">{{ downloading() ? 'Préparation…' : 'Télécharger le PDF' }}</button> }
    </div>
    @if (error()) { <p class="error notice">{{ error() }}</p> }

    @if (report(); as r) {
      @if (!r.before) {
        <section class="card">
          <p><strong>La mesure n’a pas encore commencé.</strong></p>
          @if (r.mode === 'MESURE') {
            <p class="muted">Elle commencera au premier signal du boîtier. Le bilan la comparera ensuite à la période avec alertes.</p>
          } @else {
            <p class="muted">Le bilan compare une période de mesure, sans alertes, à la période qui suit. Commencez une mesure dans les <a routerLink="/reglages">Réglages</a>.</p>
          }
        </section>
      } @else {
        <p class="headline">{{ headline(r) }}</p>
        <section class="card">
          <table>
            <thead>
              <tr>
                <th>Indicateur</th>
                <th>Avant<span class="faint small">{{ span(r.before) }}</span></th>
                <th>Après<span class="faint small">{{ r.after ? span(r.after) : 'pas encore commencé' }}</span></th>
              </tr>
            </thead>
            <tbody>
              @for (line of lines; track line.label) {
                <tr>
                  <td>{{ line.label }}</td>
                  <td class="num">{{ line.value(r.before) }}</td>
                  <td class="num" [class.better]="better(line, r)">{{ r.after ? line.value(r.after) : '–' }}</td>
                </tr>
              }
            </tbody>
          </table>
          <p class="faint small">Seuil « client non servi » : {{ duration(r.thresholdSeconds) }}. Une attente va de l’arrivée des clients au premier plat posé.</p>
        </section>
      }
    } @else if (!error()) {
      <p class="muted">Chargement…</p>
    }
  `,
  styles: `
    .notice { margin-bottom: 14px; }
    .headline { font-size: 20px; line-height: 28px; font-weight: 600; margin: 0 0 var(--gap); }
    table { width: 100%; border-collapse: collapse; }
    th { text-align: left; font-weight: 500; padding: 0 12px 12px 0; vertical-align: bottom; }
    th span { display: block; font-weight: 400; }
    td { padding: 14px 12px 14px 0; border-top: 1px solid var(--rule); }
    td.better { color: var(--free); font-weight: 600; }
    .card > p.small { margin-top: 14px; }
  `,
})
export class PilotReportPage implements OnInit {
  private readonly api = inject(ApiService);
  readonly report = signal<PilotReport | null>(null);
  readonly error = signal<string | null>(null);
  readonly downloading = signal(false);
  readonly duration = formatWait;

  readonly lines: Line[] = [
    { label: 'Attente moyenne « client non servi »', value: (p) => this.duration(p.averageWaitSeconds), lowerIsBetter: (p) => p.averageWaitSeconds },
    { label: 'Attente médiane', value: (p) => this.duration(p.medianWaitSeconds), lowerIsBetter: (p) => p.medianWaitSeconds },
    {
      label: 'Attentes au-delà du seuil',
      value: (p) => `${p.waitsOverThreshold} sur ${p.waits}`,
      lowerIsBetter: (p) => (p.waits ? p.waitsOverThreshold / p.waits : null),
    },
    { label: 'Délai moyen pour débarrasser', value: (p) => this.duration(p.averageToClearSeconds), lowerIsBetter: (p) => p.averageToClearSeconds },
    { label: 'Tables tournées par service', value: (p) => (p.seatingsPerService === null ? '–' : p.seatingsPerService.toLocaleString('fr-FR')) },
    {
      label: 'Taux de fausses alertes',
      value: (p) => (p.falseAlarmRate === null ? 'sans alerte' : `${Math.round(p.falseAlarmRate * 100)} % (${p.falseAlarms} / ${p.alerts})`),
    },
  ];

  ngOnInit(): void {
    this.api.pilotReport().subscribe({
      next: (report) => this.report.set(report),
      error: () => this.error.set('Bilan indisponible. Il est réservé au gérant.'),
    });
  }

  /** La phrase en tête du bilan, avec le même arrondi que le PDF. */
  headline(r: PilotReport): string {
    if (!r.after || r.waitChange === null) return 'Mesure en cours : la comparaison viendra avec les alertes actives.';
    const percent = Math.round(Math.abs(r.waitChange) * 100);
    if (r.waitChange < 0) return `L’attente moyenne a baissé de ${percent} % depuis l’activation des alertes.`;
    return r.waitChange === 0 ? 'L’attente moyenne n’a pas changé depuis l’activation des alertes.'
      : `L’attente moyenne a augmenté de ${percent} % depuis l’activation des alertes.`;
  }

  /** « 18 nov. → 24 nov. · 7 j ». Une période qui s'arrête à minuit finit la veille. */
  span(p: PilotPeriod): string {
    const day = (iso: string, back = 0) =>
      new Date(Date.parse(iso) - back).toLocaleDateString('fr-FR', { day: 'numeric', month: 'short' });
    return `${day(p.from)} → ${day(p.to, 1000)} · ${p.days.toLocaleString('fr-FR')} j`;
  }

  better(line: Line, r: PilotReport): boolean {
    if (!line.lowerIsBetter || !r.before || !r.after) return false;
    const before = line.lowerIsBetter(r.before);
    const after = line.lowerIsBetter(r.after);
    return before !== null && after !== null && after < before;
  }

  download(): void {
    this.downloading.set(true);
    this.api.pilotReportPdf().subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `bilan-pilote-${this.report()?.restaurantCode ?? 'site'}.pdf`;
        link.click();
        URL.revokeObjectURL(url);
        this.downloading.set(false);
      },
      error: () => {
        this.error.set('Le PDF n’a pas pu être préparé.');
        this.downloading.set(false);
      },
    });
  }
}

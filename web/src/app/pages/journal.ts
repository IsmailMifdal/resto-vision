import { Component, OnInit, inject, signal } from '@angular/core';
import { ApiService } from '../core/api.service';
import { AlertType, FALSE_ALARM_REASONS, Journal, JournalEntry } from '../core/models';
import { SessionService } from '../core/session.service';

const TYPE_LABELS: Record<AlertType, string> = {
  UNSERVED: 'Non servis',
  TO_CLEAR: 'À débarrasser',
  QUEUE_LENGTH: 'File trop longue',
  EXIT_BLOCKED: 'Sortie encombrée',
};

/** Date du jour en heure locale, au format AAAA-MM-JJ. */
function isoDay(date: Date): string {
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

/** Journal des alertes du site : ce qui a été signalé, pris en charge ou déclaré faux, sur une période. */
@Component({
  selector: 'app-journal',
  template: `
    <div class="page-head">
      <div>
        <h1>Journal</h1>
        <p>Toutes les alertes du site, et celles que l’équipe a signalées comme fausses.</p>
      </div>
      <form class="period" (submit)="apply($event)">
        <label>Du <input type="date" name="from" [value]="from()" [max]="to()"></label>
        <label>au <input type="date" name="to" [value]="to()" [max]="today"></label>
        <button type="submit">Afficher</button>
      </form>
    </div>
    @if (error()) { <p class="error notice">{{ error() }}</p> }

    @if (journal(); as j) {
      <div class="figures">
        <div class="card"><span class="muted small">Alertes</span><strong class="num">{{ j.total }}</strong></div>
        <div class="card"><span class="muted small">Fausses alertes</span><strong class="num">{{ j.falseAlarms }}</strong></div>
        <div class="card" [class.warn]="(j.falseAlarmRate ?? 0) > 0.1">
          <span class="muted small">Taux de fausses alertes</span>
          <strong class="num">{{ rate(j) }}</strong>
          <span class="faint small">Objectif : moins de 10 %</span>
        </div>
      </div>

      <section class="card">
        <table>
          <thead>
            <tr><th>Heure</th><th>Zone</th><th>Alerte</th><th>Suite</th>@if (j.entries.some(hasReporter)) {<th>Signalée par</th>}</tr>
          </thead>
          <tbody>
            @for (entry of j.entries; track entry.id) {
              <tr [class.false]="entry.falseAlarmAt">
                <td class="num">{{ when(entry.createdAt) }}</td>
                <td><strong>{{ entry.zoneCode }}</strong></td>
                <td>{{ types[entry.type] }}</td>
                <td>{{ outcome(entry) }}</td>
                @if (j.entries.some(hasReporter)) { <td class="muted small">{{ entry.reportedBy ?? '' }}</td> }
              </tr>
            } @empty {
              <tr><td colspan="5" class="muted">Aucune alerte sur cette période.</td></tr>
            }
          </tbody>
        </table>
      </section>
    } @else if (!error()) {
      <p class="muted">Chargement…</p>
    }
  `,
  styles: `
    .notice { margin-bottom: 14px; }
    .period { display: flex; align-items: end; gap: 10px; flex-wrap: wrap; }
    .period label { display: grid; gap: 6px; color: var(--muted); }
    .figures { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: var(--gap); margin-bottom: var(--gap); }
    .figures .card { display: grid; gap: 4px; }
    .figures strong { font-size: 28px; line-height: 34px; font-weight: 600; }
    .figures .warn strong { color: var(--alert); }
    table { width: 100%; border-collapse: collapse; }
    th { text-align: left; font-weight: 500; color: var(--muted); padding: 0 12px 10px 0; }
    td { padding: 12px 12px 12px 0; border-top: 1px solid var(--rule); vertical-align: top; }
    td strong { font-weight: 600; }
    tr.false td:nth-child(4) { color: var(--alert); }
    @media (max-width: 800px) { .figures { grid-template-columns: 1fr; } }
  `,
})
export class JournalPage implements OnInit {
  private readonly api = inject(ApiService);
  readonly session = inject(SessionService).session();
  readonly types = TYPE_LABELS;
  readonly today = isoDay(new Date());
  readonly to = signal(this.today);
  readonly from = signal(isoDay(new Date(Date.now() - 6 * 86_400_000)));
  readonly journal = signal<Journal | null>(null);
  readonly error = signal<string | null>(null);
  readonly hasReporter = (entry: JournalEntry) => entry.reportedBy !== null;

  ngOnInit(): void {
    this.load();
  }

  apply(event: Event): void {
    event.preventDefault();
    const data = new FormData(event.target as HTMLFormElement);
    const from = String(data.get('from') ?? '');
    const to = String(data.get('to') ?? '');
    if (!from || !to || from > to) {
      this.error.set('Choisissez une période dont le début est avant la fin.');
      return;
    }
    this.from.set(from);
    this.to.set(to);
    this.load();
  }

  private load(): void {
    this.api.journal(this.from(), this.to()).subscribe({
      next: (journal) => {
        this.journal.set(journal);
        this.error.set(null);
      },
      error: () => this.error.set('Journal indisponible. Vérifiez que le backend tourne.'),
    });
  }

  /** « 8 % », ou un tiret sans alerte. */
  rate(journal: Journal): string {
    return journal.falseAlarmRate === null ? '—' : `${Math.round(journal.falseAlarmRate * 100)} %`;
  }

  /** « lun. 12 janv. 12:41 ». */
  when(iso: string): string {
    const date = new Date(iso);
    return date.toLocaleDateString('fr-FR', { weekday: 'short', day: 'numeric', month: 'short' })
      + ' ' + date.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
  }

  /** Ce qu'il est advenu de l'alerte. */
  outcome(entry: JournalEntry): string {
    if (entry.falseAlarmAt) {
      return 'Fausse alerte' + (entry.falseAlarmReason ? ` : ${FALSE_ALARM_REASONS[entry.falseAlarmReason].toLowerCase()}` : '');
    }
    if (entry.acknowledgedAt) {
      const minutes = Math.max(0, Math.round((Date.parse(entry.acknowledgedAt) - Date.parse(entry.createdAt)) / 60_000));
      return `Prise en charge en ${minutes} min`;
    }
    return entry.resolvedAt ? 'Résolue sans prise en charge' : 'En cours';
  }
}

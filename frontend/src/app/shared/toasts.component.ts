import { Component, inject } from '@angular/core';
import { NotificationService } from '../core/notification.service';

const ICONES: Record<string, string> = { success: '✓', error: '!', info: 'i' };

@Component({
  selector: 'app-toasts',
  standalone: true,
  template: `
    <div class="toasts" aria-live="polite">
      @for (t of notif.toasts(); track t.id) {
        <div class="toast toast-{{ t.type }}" (click)="notif.dismiss(t.id)">
          <span class="toast-ico">{{ icones[t.type] }}</span>{{ t.message }}
        </div>
      }
    </div>`,
})
export class ToastsComponent {
  notif = inject(NotificationService);
  icones = ICONES;
}

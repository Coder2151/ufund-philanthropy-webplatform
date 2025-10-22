import { Component } from '@angular/core';
import { NeedService, Need } from '../services/need.service';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-admin',
  templateUrl: './admin.component.html'
})
export class AdminComponent {
  model: Need = { name: '', cost: 0, quantity: 0, type: '' };
  message = '';

  constructor(public auth: AuthService, private needs: NeedService) {}

  add() {
    if (!this.auth.isManager()) { this.message = 'Manager only'; return; }
    const n = { ...this.model };
    if (!n.name.trim()) { this.message = 'Name required'; return; }
    this.needs.create(n).subscribe({
      next: _ => { this.message = 'Added'; this.model = { name: '', cost: 0, quantity: 0, type: '' }; },
      error: _ => this.message = 'Failed'
    });
  }
}

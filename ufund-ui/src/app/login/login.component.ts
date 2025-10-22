import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html'
})
export class LoginComponent {
  username = '';
  message = '';

  constructor(private auth: AuthService, private router: Router) {}

  submit() {
    const name = this.username.trim();
    if (!name) { this.message = 'Enter a username'; return; }
    this.auth.login(name).subscribe({
      next: () => {
        const dest = this.auth.isManager() ? '/admin' : '/needs';
        this.router.navigate([dest]);
      },
      error: () => this.message = 'Login failed'
    });
  }
}

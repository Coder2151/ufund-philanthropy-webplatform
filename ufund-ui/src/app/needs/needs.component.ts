import { Component, OnInit } from '@angular/core';
import { NeedService, Need } from '../services/need.service';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-needs',
  templateUrl: './needs.component.html'
})
export class NeedsComponent implements OnInit {
  needs: Need[] = [];
  selected?: Need;

  constructor(
    private needSvc: NeedService,
    private router: Router,
    public auth: AuthService
  ) {}

  ngOnInit(): void { this.getNeeds(); }

  getNeeds(): void {
    this.needSvc.list().subscribe(needs => this.needs = needs);
  }

  onSelect(n: Need): void {
    this.selected = n;
  }

  gotoDetail(): void {
    if (this.selected) this.router.navigate(['/detail', this.selected.name]);
  }

  onDelete(name: string): void {
    if (!confirm(`Remove need '${name}'? This cannot be undone.`)) return;
    this.needSvc.remove(name).subscribe(() => {
      // Refresh the list and clear selection
      this.getNeeds();
      if (this.selected?.name === name) this.selected = undefined;
    });
  }
}

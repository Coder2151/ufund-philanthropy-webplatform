import { Component, OnInit } from '@angular/core';
import { NeedService, Need } from '../services/need.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-needs',
  templateUrl: './needs.component.html'
})
export class NeedsComponent implements OnInit {
  needs: Need[] = [];
  selected?: Need;

  constructor(private needSvc: NeedService, private router: Router) {}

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
}

import { Component, OnInit } from '@angular/core';
import { NeedService, Need } from '../services/need.service';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html'
})
export class DashboardComponent implements OnInit {
  topNeeds: Need[] = [];
  constructor(private needSvc: NeedService) {}
  ngOnInit(): void {
    this.needSvc.list().subscribe(needs => this.topNeeds = needs.slice(0, 4));
  }
}

import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Location } from '@angular/common';
import { NeedService, Need } from '../services/need.service';

@Component({
  selector: 'app-need-detail',
  templateUrl: './need-detail.component.html'
})
export class NeedDetailComponent implements OnInit {
  need?: Need;
  edit: Need = { name: '', cost: 0, quantity: 0, type: '' };

  constructor(
    private route: ActivatedRoute,
    private needSvc: NeedService,
    private location: Location
  ) {}

  ngOnInit(): void {
    const name = this.route.snapshot.paramMap.get('name') || '';
    this.needSvc.get(name).subscribe(n => { this.need = n; this.edit = { ...n }; });
  }

  save(): void {
    if (!this.need) return;
    this.needSvc.update(this.need.name, this.edit).subscribe(n => this.need = n);
  }

  goBack(): void { this.location.back(); }
}

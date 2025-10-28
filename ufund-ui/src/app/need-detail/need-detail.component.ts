import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Location } from '@angular/common';
import { NeedService, Need } from '../services/need.service';
import { AuthService } from '../services/auth.service';
import { BasketService } from '../services/basket.service';

@Component({
  selector: 'app-need-detail',
  templateUrl: './need-detail.component.html'
})
export class NeedDetailComponent implements OnInit {
  need?: Need;
  edit: Need = { name: '', cost: 0, quantity: 0, type: '' };
  addQty: number = 1;

  constructor(
    private route: ActivatedRoute,
    private needSvc: NeedService,
    private location: Location,
    public auth: AuthService,
    private basketSvc: BasketService
  ) {}

  ngOnInit(): void {
    const name = this.route.snapshot.paramMap.get('name') || '';
    this.needSvc.get(name).subscribe(n => { this.need = n; this.edit = { ...n }; });
  }

  save(): void {
    if (!this.need) return;
    this.needSvc.update(this.need.name, this.edit).subscribe(n => this.need = n);
  }

  addToBasket(): void {
    if (!this.need) return;
    this.basketSvc.add(this.need.name, this.addQty).subscribe(() => {
      // Refresh the need to show updated quantity
      this.needSvc.get(this.need!.name).subscribe(n => this.need = n);
    });
  }

  goBack(): void { this.location.back(); }
}

import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Location } from '@angular/common';
import { NeedService, Need } from '../services/need.service';
import { AuthService } from '../services/auth.service';
import { BasketService } from '../services/basket.service';

/**
 * Need detail page
 * - Manager can edit and save
 * - Helper can add to basket
 * 
 * @version 1.0
 * @author Aarush Shetty
 */
@Component({
  selector: 'app-need-detail',
  templateUrl: './need-detail.component.html'
})
export class NeedDetailComponent implements OnInit {
  need?: Need;
  edit!: Need;            // mutable clone for form
  addQty: number = 1;

  constructor(
    private route: ActivatedRoute,
    private location: Location,
    private needSvc: NeedService,
    public auth: AuthService,
    private basketSvc: BasketService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;
    this.needSvc.get(id).subscribe(n => {
      this.need = n;
      // shallow clone (clone array fields)
      this.edit = { ...n, categories: [...(n.categories ?? [])] };
    });
  }

  save(): void {
    if (!this.need) return;
    this.needSvc.update(this.need.id, this.edit).subscribe(n => this.need = n);
  }

  addToBasket(): void {
    if (!this.need) return;
    this.basketSvc.add({ kind: 'need', id: this.need.id }).subscribe();
  }

  goBack(): void { this.location.back(); }
}

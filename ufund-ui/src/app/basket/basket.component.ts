import { Component, OnInit } from '@angular/core';
import { BasketService, Basket } from '../services/basket.service';
import { NeedService } from '../services/need.service';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-basket',
  templateUrl: './basket.component.html'
})
export class BasketComponent implements OnInit {
  basket?: Basket;
  names: string[] = [];
  msg = '';

  constructor(
    private basketSvc: BasketService,
    private needs: NeedService,
    public auth: AuthService
  ) {}

  ngOnInit(): void {
    this.refresh();
    this.needs.list().subscribe(ns => this.names = ns.map(n => n.name));
  }

  refresh() { this.basketSvc.get().subscribe(b => this.basket = b); }
  add(name: string) {
    if (!name) return;
    this.basketSvc.add(name, 1).subscribe(_ => this.refresh());
  }
  remove(name: string, qty?: number) {
    this.basketSvc.remove(name, qty).subscribe(_ => this.refresh());
  }
  checkout() {
    this.basketSvc.checkout().subscribe(_ => { this.msg = 'Checked out!'; this.refresh(); });
  }
}

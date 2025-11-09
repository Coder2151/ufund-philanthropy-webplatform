/**
 * BasketComponent — shows items and allows checkout/clear.
 * @version 1.0
 * @author CJ Refsnider
 */
import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BasketService, BasketItem } from '../services/basket.service';

@Component({
  selector: 'app-basket',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './basket.component.html',
  styleUrls: ['./basket.component.css']
})
export class BasketComponent implements OnInit {
  items = signal<BasketItem[]>([]);
  total = signal<number>(0);
  message = signal<string>('');

  constructor(private api: BasketService) {}

  ngOnInit(): void { this.refresh(); }

  refresh(): void {
    this.api.view().subscribe(res => this.items.set(res.items ?? []));
    this.total.set(0);
  }

  remove(index: number): void {
    this.api.remove(index).subscribe(() => this.refresh());
  }

  checkout(): void {
    this.api.checkout().subscribe(res => {
      this.total.set(res.total ?? 0);
      this.message.set(`Checkout total: ${this.total()}`);
    });
  }

  clear(): void {
    this.api.clear().subscribe(() => { this.refresh(); this.message.set('Basket cleared'); });
  }
}

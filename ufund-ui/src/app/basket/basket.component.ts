/**
 * BasketComponent — shows items and allows checkout/clear.
 * @version 1.0
 * @author CJ Refsnider
 */
import { Component, OnInit, AfterViewInit, signal, computed } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { BasketService, BasketItem } from '../services/basket.service';

@Component({
  selector: 'app-basket',
  standalone: true,
  imports: [CommonModule, CurrencyPipe],
  templateUrl: './basket.component.html',
  styleUrls: ['./basket.component.css']
})
export class BasketComponent implements OnInit, AfterViewInit {
  items = signal<BasketItem[]>([]);
  total = signal<number>(0);
  message = signal<string>('');

  // Computed aggregated items (combines duplicates by kind+id)
  aggregatedItems = computed(() => {
    const itemMap = new Map<string, BasketItem>();
    for (const item of this.items()) {
      const key = `${item.kind}:${item.id}`;
      if (itemMap.has(key)) {
        const existing = itemMap.get(key)!;
        existing.quantity = (existing.quantity || 1) + (item.quantity || 1);
      } else {
        itemMap.set(key, { ...item, quantity: item.quantity || 1 });
      }
    }
    return Array.from(itemMap.values());
  });

  constructor(private api: BasketService) {}

  ngOnInit(): void { this.refresh(); }

  refresh(): void {
    // trigger a fresh load; subscribers will be updated via service.state$
    this.api.view().subscribe(res => this.items.set(res.items ?? []));
    this.total.set(0);
  }

  // Subscribe to basket state so add/remove from other components update this view
  ngAfterViewInit(): void {
    this.api.state$.subscribe(s => this.items.set(s.items ?? []));
  }

  remove(index: number): void {
    // Find the aggregated item to remove
    const toRemove = this.aggregatedItems()[index];
    if (!toRemove) return;
    
    // Remove ALL instances of this item from the actual basket
    const remaining = this.items().filter(item => !(item.kind === toRemove.kind && item.id === toRemove.id));
    
    // Use the basket service to remove this item and refresh
    // We'll remove one occurrence at a time by using the first match
    const firstIndex = this.items().findIndex(item => item.kind === toRemove.kind && item.id === toRemove.id);
    if (firstIndex >= 0) {
      this.api.remove(firstIndex).subscribe(() => this.refresh());
    }
  }

  checkout(): void {
    this.api.checkout().subscribe({
      next: (res) => {
        const formattedTotal = new CurrencyPipe('en-US').transform(res.total ?? 0, 'USD', 'symbol', '1.2-2') || '0';
        const totalQty = res.totalQuantity ?? 0;
        this.message.set(`✓ Checkout successful! Total: ${formattedTotal}. Items purchased: ${totalQty}`);
        // Clear the basket after a short delay so the message appears first
        setTimeout(() => this.refresh(), 1500);
      },
      error: (err) => {
        console.error('Checkout failed:', err);
        this.message.set(`✗ Checkout failed: ${err.error?.error || err.message}`);
      }
    });
  }

  clear(): void {
    this.api.clear().subscribe(() => { this.refresh(); this.message.set('Basket cleared'); });
  }

  getBasketTotal(): number {
    return this.aggregatedItems().reduce((sum, item) => sum + ((item.price || 0) * (item.quantity || 1)), 0);
  }
}

/**
 * HelperBundlesComponent — Helper-facing list of Bundles with quantity selector and Add-to-Basket.
 * @version 1.0
 * @author CJ Refsnider
 */
import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Bundle, BundleService } from '../services/bundle.service';
import { BasketService } from '../services/basket.service';

@Component({
  selector: 'app-helper-bundles',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './helper-bundles.component.html',
  styleUrls: ['./helper-bundles.component.css']
})
export class HelperBundlesComponent implements OnInit {
  loading = signal<boolean>(false);
  error = signal<string | null>(null);
  bundles = signal<Bundle[]>([]);
  quantities = signal<{ [bundleId: string]: number }>({});
  toast = signal<string>('');
  search = signal<string>('');

  filtered = computed(() => {
    const q = this.search().toLowerCase();
    return this.bundles().filter(b => 
      b.name.toLowerCase().includes(q) || 
      b.description?.toLowerCase().includes(q)
    );
  });
  empty = computed(() => !this.loading() && this.filtered().length === 0);

  constructor(private api: BundleService, private basket: BasketService) {}

  ngOnInit(): void { this.fetch(); }

  fetch(): void {
    this.loading.set(true);
    this.api.list().subscribe({
      next: (data: Bundle[]) => { this.bundles.set(data ?? []); this.loading.set(false); },
      error: (e: Error) => { this.error.set(e?.message ?? 'Failed to load bundles'); this.loading.set(false); }
    });
  }

  getQuantity(bundleId: string): number {
    return this.quantities()[bundleId] ?? 1;
  }

  setQuantity(bundleId: string, qty: number): void {
    this.quantities.set({ ...this.quantities(), [bundleId]: qty });
  }

  add(b: Bundle): void {
    const qty = this.getQuantity(b.id);
    if (qty <= 0) {
      this.showToast(`❌ Please enter a quantity greater than 0`);
      return;
    }
    this.basket.add({ kind: 'bundle', id: b.id, quantity: qty }).subscribe({
      next: () => {
        this.showToast(`✓ Added ${qty} "${b.name}" to basket`);
        this.setQuantity(b.id, 1);
      },
      error: (e: Error) => { this.showToast(e?.message ?? 'Failed to add'); }
    });
  }

  private showToast(msg: string): void {
    this.toast.set(msg);
    setTimeout(() => this.toast.set(''), 2500);
  }
}

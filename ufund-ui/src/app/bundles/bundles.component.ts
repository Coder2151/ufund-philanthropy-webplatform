/**
 * BundlesComponent — Helper-facing list of Bundles with Add-to-Basket.
 * @version 1.0
 * @author CJ Refsnider
 */
import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Bundle, BundleService } from '../services/bundle.service';
import { BasketService } from '../services/basket.service';

@Component({
  selector: 'app-bundles',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './bundles.component.html',
  styleUrls: ['./bundles.component.css']
})
export class BundlesComponent implements OnInit {
  loading = signal<boolean>(false);
  error = signal<string | null>(null);
  bundles = signal<Bundle[]>([]);
  empty = computed(() => !this.loading() && this.bundles().length === 0);
  toast = signal<string>('');

  constructor(private api: BundleService, private basket: BasketService) {}

  ngOnInit(): void { this.fetch(); }

  fetch(): void {
    this.loading.set(true);
    this.api.list().subscribe({
      next: (data: Bundle[]) => { this.bundles.set(data ?? []); this.loading.set(false); },
      error: (e: Error) => { this.error.set(e?.message ?? 'Failed to load bundles'); this.loading.set(false); }
    });
  }

  add(b: Bundle): void {
    this.basket.add({ kind: 'bundle', id: b.id }).subscribe({
      next: () => { this.toast.set(`Added "${b.name}" to basket`); setTimeout(() => this.toast.set(''), 1200); },
      error: (e: Error) => { this.toast.set(e?.message ?? 'Failed to add'); setTimeout(() => this.toast.set(''), 1500); }
    });
  }
}

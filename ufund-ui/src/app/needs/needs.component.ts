/**
 * NeedsComponent — Helper-facing Needs & Bundles list with tabs
 * @version 1.2
 * @author Aarush Shetty
 */
import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { Need, NeedService } from '../services/need.service';
import { AuthService } from '../services/auth.service';
import { BasketService } from '../services/basket.service';
import { AdminBundlesComponent } from '../admin-bundles/admin-bundles.component';
import { HelperBundlesComponent } from '../helper-bundles/helper-bundles.component';
import { PriorityBadgeComponent } from '../shared/priority-badge/priority-badge.component';

@Component({
  selector: 'app-needs',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, PriorityBadgeComponent, AdminBundlesComponent, HelperBundlesComponent],
  templateUrl: './needs.component.html',
  styleUrls: ['./needs.component.css']
})
export class NeedsComponent implements OnInit {
  // Category options (can be centralized later)
  readonly allCategories = ['Clothing', "Men's", "Women's", "Child's", 'Food', 'Non-Perishable', 'Hygiene'];

  // Tab state
  activeTab = signal<'needs' | 'bundles'>('needs');

  // UI state
  search = signal<string>('');
  selectedCats = signal<string[]>([]);
  sortMode = signal<'priorityDesc' | 'neededByAsc'>('priorityDesc');
  needQuantities = signal<{ [needId: string]: number }>({});
  message = signal<string>('');

  // Data
  loading = signal<boolean>(false);
  needs = signal<Need[]>([]);
  error = signal<string | null>(null);
  empty = computed(() => !this.loading() && this.needs().length === 0);

  constructor(private api: NeedService, public auth: AuthService, private basketSvc: BasketService) {}

  ngOnInit(): void {
    this.fetch();
  }

  toggleCategory(cat: string): void {
    const s = new Set(this.selectedCats());
    s.has(cat) ? s.delete(cat) : s.add(cat);
    this.selectedCats.set([...s]);
    this.fetch();
  }
  isSelected(cat: string): boolean { return this.selectedCats().includes(cat); }
  onEnter(): void { this.fetch(); }
  onSortChange(): void { this.fetch(); }

  clearFilters(): void {
    this.selectedCats.set([]);
    this.search.set('');
    this.sortMode.set('priorityDesc');
    this.fetch();
  }

  addToBasket(need: Need): void {
    const qty = this.getQuantityForNeed(need.id);
    if (qty <= 0) {
      this.message.set(`❌ Please enter a quantity greater than 0`);
      // Auto-clear message after 4 seconds
      setTimeout(() => this.message.set(''), 4000);
      return;
    }
    this.basketSvc.add({ kind: 'need', id: need.id, quantity: qty }).subscribe({
      next: () => {
        this.message.set(`✓ Added ${qty} \"${need.name}\" to basket`);
        this.clearQuantityForNeed(need.id);
        // Auto-clear message after 4 seconds
        setTimeout(() => this.message.set(''), 4000);
      },
      error: (err) => {
        console.error('Add to basket failed', err);
        this.message.set(`❌ Failed to add to basket`);
        // Auto-clear message after 4 seconds
        setTimeout(() => this.message.set(''), 4000);
      }
    });
  }

  getQuantityForNeed(needId: string): number {
    const val = this.needQuantities()[needId];
    return val !== undefined ? val : 1;
  }

  setQuantityForNeed(needId: string, qty: number): void {
    const updated = { ...this.needQuantities() };
    updated[needId] = qty;
    this.needQuantities.set(updated);
  }

  clearQuantityForNeed(needId: string): void {
    const updated = { ...this.needQuantities() };
    delete updated[needId];
    this.needQuantities.set(updated);
  }

  private fetch(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.list({
      search: this.search().trim() || undefined,
      categories: this.selectedCats(),
      sort: this.sortMode()
    }).subscribe({
      next: data => { this.needs.set(data ?? []); this.loading.set(false); },
      error: (err: any) => { 
        const message = err?.error?.message || err?.message || 'Failed to load needs. Please try again.';
        this.error.set(message); 
        this.loading.set(false); 
      }
    });
  }
}



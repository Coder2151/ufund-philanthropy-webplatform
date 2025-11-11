/**
 * NeedsComponent — Helper-facing Needs list
 * @version 1.1
 * @author Aarush Shetty
 */
import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { Need, NeedService } from '../services/need.service';
import { AuthService } from '../services/auth.service';
import { BasketService } from '../services/basket.service';
import { PriorityBadgeComponent } from '../shared/priority-badge/priority-badge.component';

@Component({
  selector: 'app-needs',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, PriorityBadgeComponent],
  templateUrl: './needs.component.html',
  styleUrls: ['./needs.component.css']
})
export class NeedsComponent implements OnInit {
  // Category options (can be centralized later)
  readonly allCategories = ['Clothing', "Men's", "Women's", "Child's", 'Food', 'Non-Perishable', 'Hygiene'];

  // UI state
  search = signal<string>('');
  selectedCats = signal<string[]>([]);
  sortMode = signal<'priorityDesc' | 'neededByAsc'>('priorityDesc');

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
    this.basketSvc.add({ kind: 'need', id: need.id }).subscribe({
      next: () => window.alert(`Added \"${need.name}\" to basket`),
      error: (err) => {
        console.error('Add to basket failed', err);
        window.alert('Failed to add to basket');
      }
    });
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



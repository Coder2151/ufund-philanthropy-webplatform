/**
 * NeedsComponent — Helper-facing Needs list
 *
 * v1.1 — Adds search, category filters, sort (priority/neededBy),
 *        and uses PriorityBadge next to each item.
 *
 * @version 1.1
 */
import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Need, NeedService } from '../services/need.service';
import { PriorityBadgeComponent } from '../shared/priority-badge/priority-badge.component';

@Component(
  {
  selector: 'app-needs',
  standalone: true,
  imports: [CommonModule, FormsModule, PriorityBadgeComponent],
  templateUrl: './needs.component.html',
  styleUrls: ['./needs.component.css']
}
)
export class NeedsComponent implements OnInit 
{

  // Hard-coded categories for Sprint 3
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

  constructor(private api: NeedService) 
  {

  }

  ngOnInit(): void 
  {
    this.fetch();
  }

  toggleCategory(cat: string): void 
  {
    const s = new Set(this.selectedCats());
    s.has(cat) ? s.delete(cat) : s.add(cat);
    this.selectedCats.set([...s]);
    this.fetch();
  }

  isSelected(cat: string): boolean 
  {
    return this.selectedCats().includes(cat);
  }

  onEnter(): void { this.fetch(); 

  }
  onSortChange(): void { this.fetch(); 

  }

  clearFilters(): void 
  {
    this.selectedCats.set([]);
    this.search.set('');
    this.sortMode.set('priorityDesc');
    this.fetch();
  }

  private fetch(): void 
  {
    this.loading.set(true);
    this.error.set(null);
    this.api.list(
      {
      search: this.search().trim() || undefined,
      categories: this.selectedCats(),
      sort: this.sortMode()
    }
  ).subscribe(
      {
      next: (data) => 
        {
           this.needs.set(data ?? []); this.loading.set(false); 

      },
      error: (e) => 
        {
          this.error.set(e?.message ?? 'Failed to load needs.'); this.loading.set(false); 

      }
    }
  );
  }
}

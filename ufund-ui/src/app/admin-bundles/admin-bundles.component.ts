/**
 * AdminBundlesComponent — Manager interface for creating/editing bundles.
 * @version 1.0
 * @author CJ Refsnider
 */
import { Component, OnInit, signal, computed, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Bundle, BundleService } from '../services/bundle.service';
import { NeedService } from '../services/need.service';
import { Need } from '../services/need.service';

@Component({
  selector: 'app-admin-bundles',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-bundles.component.html',
  styleUrls: ['./admin-bundles.component.css']
})
export class AdminBundlesComponent implements OnInit {
  @Input() createOnly = false;
  @Input() viewOnly = false;
  
  mode = signal<'list' | 'create' | 'edit'>('list');
  loading = signal<boolean>(false);
  error = signal<string | null>(null);
  bundles = signal<Bundle[]>([]);
  needs = signal<Need[]>([]);
  toast = signal<string>('');
  search = signal<string>('');

  filtered = computed(() => {
    const q = this.search().toLowerCase();
    return this.bundles().filter(b => 
      b.name.toLowerCase().includes(q) || 
      b.description?.toLowerCase().includes(q)
    );
  });

  // Form state
  form = signal<Partial<Bundle>>({});
  editing = signal<Bundle | null>(null);

  empty = computed(() => !this.loading() && this.filtered().length === 0);

  constructor(private bundleService: BundleService, private needService: NeedService) {}

  ngOnInit(): void {
    this.fetchNeeds();
    if (this.createOnly) {
      this.startCreate();
    } else {
      this.fetchBundles();
    }
  }

  fetchBundles(): void {
    this.loading.set(true);
    this.bundleService.list().subscribe({
      next: (data: Bundle[]) => {
        this.bundles.set(data ?? []);
        this.loading.set(false);
      },
      error: (e: Error) => {
        this.error.set(e?.message ?? 'Failed to load bundles');
        this.loading.set(false);
      }
    });
  }

  fetchNeeds(): void {
    this.needService.list().subscribe({
      next: (data: Need[]) => this.needs.set(data ?? []),
      error: (e: Error) => console.error('Failed to load needs:', e?.message)
    });
  }

  startCreate(): void {
    this.form.set({ contents: {} });
    this.editing.set(null);
    this.error.set(null);
    this.mode.set('create');
  }

  startEdit(bundle: Bundle): void {
    // Ensure contents object is properly set
    const formData = {
      id: bundle.id,
      name: bundle.name,
      description: bundle.description || '',
      price: bundle.price,
      contents: { ...(bundle.contents || {}) }
    };
    this.form.set(formData);
    this.editing.set(bundle);
    this.error.set(null);
    this.mode.set('edit');
  }

  cancel(): void {
    this.mode.set('list');
    this.form.set({});
    this.editing.set(null);
    this.error.set(null);
  }

  save(): void {
    const current = this.form();
    if (!current.name?.trim()) {
      this.error.set('Bundle name is required');
      return;
    }
    if (!current.description?.trim()) {
      this.error.set('Description is required');
      return;
    }
    if ((current.price ?? 0) < 0) {
      this.error.set('Price cannot be negative');
      return;
    }

    const contents = Object.entries(current.contents || {})
      .filter(([_, qty]) => (qty as number) > 0)
      .reduce((acc, [need, qty]) => ({ ...acc, [need]: qty }), {});

    // Generate ID for new bundles (use name + timestamp)
    let bundleId = this.editing()?.id;
    if (!bundleId) {
      bundleId = current.name!.toLowerCase().replace(/\s+/g, '-') + '-' + Date.now();
    }

    const bundle: Bundle = {
      id: bundleId,
      name: current.name!,
      description: current.description || '',
      needIds: Object.keys(contents), // Use filtered contents keys for needIds
      price: current.price || 0,
      contents
    };

    const isEdit = !!this.editing();
    const request = isEdit 
      ? this.bundleService.update(bundle.id, bundle)
      : this.bundleService.create(bundle);

    request.subscribe({
      next: () => {
        this.showToast(`Bundle ${isEdit ? 'updated' : 'created'} successfully!`);
        this.fetchBundles();
        this.cancel();
      },
      error: (e: Error) => this.error.set(e?.message ?? 'Failed to save bundle')
    });
  }

  delete(id: string): void {
    if (!confirm('Delete this bundle?')) return;
    this.bundleService.delete(id).subscribe({
      next: () => {
        this.showToast('Bundle deleted successfully!');
        this.fetchBundles();
      },
      error: (e: Error) => this.error.set(e?.message ?? 'Failed to delete bundle')
    });
  }

  toggleContentItem(needName: string, checked: boolean): void {
    const current = this.form();
    const contents = { ...current.contents || {} };
    if (checked) {
      // When checking, set quantity to 1 if not already set
      if (!contents[needName]) {
        contents[needName] = 1;
      }
    } else {
      // When unchecking, remove the item
      delete contents[needName];
    }
    this.form.set({ ...current, contents });
  }

  setContentQuantity(needName: string, quantity: number): void {
    const current = this.form();
    const contents = { ...current.contents || {} };
    // Just update the quantity, don't remove if it's 0 (allows editing)
    contents[needName] = quantity;
    this.form.set({ ...current, contents });
  }

  getContentQuantity(needName: string): number {
    return this.form().contents?.[needName] ?? 0;
  }

  isContentChecked(needName: string): boolean {
    return this.getContentQuantity(needName) > 0;
  }

  private showToast(msg: string): void {
    this.toast.set(msg);
    setTimeout(() => this.toast.set(''), 2500);
  }
}

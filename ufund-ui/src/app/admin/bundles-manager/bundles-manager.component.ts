/**
 * BundlesManagerComponent — Admin CRUD for Bundles.
 * @author RG Stracks
 * @version 1.0
 */
import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Bundle, BundleService } from '../../services/bundle.service';

@Component({
  selector: 'app-bundles-manager',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './bundles-manager.component.html',
  styleUrls: ['./bundles-manager.component.css']
})
export class BundlesManagerComponent implements OnInit 
{
  bundles = signal<Bundle[]>([]);
  loading = signal<boolean>(false);
  error = signal<string | null>(null);

  editing = signal<boolean>(false);
  form: FormGroup;

  constructor(private api: BundleService, fb: FormBuilder) 
  {
    this.form = fb.group({
      id: ['', Validators.required],
      name: ['', Validators.required],
      description: [''],
      price: [0, [Validators.required, Validators.min(0)]],
      contentsText: [''] // "Item A=2, Item B=1"
    });
  }

  ngOnInit(): void 
  { 
    this.refresh(); 
}

  refresh(): void 
  {
    this.loading.set(true);
    this.api.list().subscribe({
      next: (data) => { this.bundles.set(data ?? []); this.loading.set(false); },
      error: e => { this.error.set(e?.message ?? 'Failed to load bundles'); this.loading.set(false); }
    });
  }

  startCreate(): void {
    this.editing.set(true);
    this.form.reset({ id: '', name: '', description: '', price: 0, contentsText: '' });
  }

  startEdit(b: Bundle): void {
    this.editing.set(true);
    const contentsText = Object.entries(b.contents || {}).map(([k, v]) => `${k}=${v}`).join(', ');
    this.form.reset({ id: b.id, name: b.name, description: b.description, price: b.price, contentsText });
  }

  cancel(): void { this.editing.set(false); }

  private parseContents(txt: string): Record<string, number> {
    const out: Record<string, number> = {};
    (txt || '').split(',').map(s => s.trim()).filter(Boolean).forEach(pair => {
      const [k, v] = pair.split('=').map(s => (s ?? '').trim());
      if (k && v && !isNaN(Number(v))) out[k] = Math.max(1, Number(v));
    });
    return out;
  }

  save(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const raw = this.form.value;
    const body: Bundle = {
      id: (raw['id'] ?? '').toString(),
      name: (raw['name'] ?? '').toString(),
      description: (raw['description'] ?? '').toString(),
      price: Number(raw['price'] ?? 0),
      contents: this.parseContents((raw['contentsText'] ?? '').toString()),
      needIds: []
    };
    // Populate needIds from contents keys
    body.needIds = Object.keys(body.contents);

    const call = this.bundles().some(b => b.id === body.id) ? this.api.update(body.id, body) : this.api.create(body);
    call.subscribe({
      next: () => { this.editing.set(false); this.refresh(); },
      error: e => this.error.set(e?.message ?? 'Save failed')
    });
  }

  remove(b: Bundle): void {
    if (!confirm(`Delete bundle "${b.name}"?`)) return;
    this.api.delete(b.id).subscribe({
      next: () => this.refresh(),
      error: e => this.error.set(e?.message ?? 'Delete failed')
    });
  }
}

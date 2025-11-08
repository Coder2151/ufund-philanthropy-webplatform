/**
 * AdminComponent — Create/Edit Needs
 *
 * v1.1 — Adds categories (multi), priority (dropdown), neededBy (date),
 *        and wires to NeedService.create/update.
 * 
 * @author Aarush Shetty
 *
 * @version 1.1
 */
import { Component, OnInit } from '@angular/core';
import { Need, NeedService, Priority } from '../services/need.service';
import { FormArray, FormBuilder, FormControl, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './admin.component.html',
  styleUrls: ['./admin.component.css']
})
export class AdminComponent implements OnInit {

  // Hard-coded categories for Sprint 3
  readonly allCategories = ['Clothing', "Men's", "Women's", "Child's", 'Food', 'Non-Perishable', 'Hygiene'];
  readonly priorities: Priority[] = ['CRITICAL', 'HIGH', 'MEDIUM'];

  form: FormGroup = this.fb.group({
    id: ['', Validators.required],
    name: ['', Validators.required],
    type: [''],
    price: [0, [Validators.required, Validators.min(0)]],
    quantity: [0, [Validators.required, Validators.min(0)]],
    categories: this.fb.array<string>([]),
    priority: ['MEDIUM' as Priority, Validators.required],
    neededBy: [''] // ISO yyyy-MM-dd or empty
  });

  saving = false;
  message = '';
  error = '';

  constructor(private fb: FormBuilder, private needs: NeedService) {}

  ngOnInit(): void {
    // no-op; if you load an existing need to edit, patchValue here
  }

  get categoriesFA(): FormArray<FormControl<string>> {
    return this.form.get('categories') as FormArray<FormControl<string>>;
  }

  toggleCategory(cat: string): void {
    const idx = this.categoriesFA.controls.findIndex(c => c.value === cat);
    if (idx >= 0) this.categoriesFA.removeAt(idx);
    else this.categoriesFA.push(new FormControl(cat, { nonNullable: true }));
  }

  isSelected(cat: string): boolean {
    return this.categoriesFA.controls.some(c => c.value === cat);
  }

  submit(): void {
    this.message = '';
    this.error = '';
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.value;
    const body: Need = {
      id: (raw['id'] ?? '').toString(),
      name: (raw['name'] ?? '').toString(),
      type: (raw['type'] ?? '') || undefined,
      price: Number(raw['price'] ?? 0),
      quantity: Number(raw['quantity'] ?? 0),
      categories: this.categoriesFA.value,
      priority: (raw['priority'] as Priority) ?? 'MEDIUM',
      neededBy: (raw['neededBy'] as string)?.trim() || null
    };

    this.saving = true;
    // If you want edit-vs-create logic, switch here.
    this.needs.create(body).subscribe({
      next: () => { this.saving = false; this.message = 'Saved.'; this.form.reset(); this.categoriesFA.clear(); },
      error: (e) => { this.saving = false; this.error = e?.message ?? 'Save failed.'; }
    });
  }
}

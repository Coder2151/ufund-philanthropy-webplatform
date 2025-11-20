import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Location } from '@angular/common';
import { NeedService, Need } from '../services/need.service';
import { AuthService } from '../services/auth.service';
import { BasketService } from '../services/basket.service';

/**
 * Need detail page
 * - Manager can edit and save
 * - Helper can add to basket
 * 
 * @version 1.1
 * @author Aarush Shetty
 */
@Component({
  selector: 'app-need-detail',
  templateUrl: './need-detail.component.html'
})
export class NeedDetailComponent implements OnInit {
  need?: Need;
  edit!: Need;            // mutable clone for form
  categoriesStr: string = '';  // UI helper for comma-separated categories
  addQty: number = 1;
  errorMessage?: string;

  constructor(
    private route: ActivatedRoute,
    private location: Location,
    private needSvc: NeedService,
    public auth: AuthService,
    private basketSvc: BasketService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;
    this.needSvc.get(id).subscribe({
      next: (n) => {
        this.need = n;
        // shallow clone (clone array fields)
        this.edit = { ...n, categories: [...(n.categories ?? [])] };
        // Convert categories array to comma-separated string for UI
        this.categoriesStr = (n.categories ?? []).join(', ');
      },
      error: (err) => {
        console.error('Failed to load need', err);
        this.errorMessage = 'Need not found or could not be loaded.';
      }
    });
  }

  save(): void {
    if (!this.need) return;
    // Ensure price is a number (fix for reset issue)
    this.edit.price = parseFloat(String(this.edit.price)) || 0;
    this.edit.quantity = parseInt(String(this.edit.quantity)) || 0;
    // Parse categories from comma-separated string
    this.edit.categories = this.categoriesStr
      .split(',')
      .map(c => c.trim())
      .filter(c => c.length > 0);
  // Remove legacy cost property if present to prevent backend overwrite
  delete (this.edit as any).cost;
  this.needSvc.update(this.need.id, this.edit).subscribe({
      next: (n) => {
        // update local state and cloned edit
        this.need = n;
        this.edit = { ...n, categories: [...(n.categories ?? [])] };
        this.categoriesStr = (n.categories ?? []).join(', ');
        this.errorMessage = undefined;
      },
      error: (err) => {
        console.error('Failed to save need', err);
        this.errorMessage = 'Failed to save changes. Please try again.';
      }
    });
  }

  addToBasket(): void {
    if (!this.need) return;
    this.basketSvc.add({ kind: 'need', id: this.need.id }).subscribe({
      next: () => window.alert('Added to basket'),
      error: (err) => {
        console.error('Add to basket failed', err);
        window.alert('Failed to add to basket');
      }
    });
  }

  delete(): void {
    if (!this.need) return;
    if (!confirm('Remove this need? This action cannot be undone.')) return;
    this.needSvc.delete(this.need.id).subscribe({
      next: () => this.goBack(),
      error: (err) => {
        console.error('Failed to delete need', err);
        this.errorMessage = 'Failed to remove need. Please try again.';
      }
    });
  }

  goBack(): void { this.location.back(); }
}

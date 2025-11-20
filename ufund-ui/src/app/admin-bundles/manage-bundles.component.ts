/**
 * ManageBundlesComponent — Full manager interface for creating/editing/deleting bundles with list view.
 * This is used when accessed at /admin/bundles route.
 * @version 1.0
 */
import { Component } from '@angular/core';
import { AdminBundlesComponent } from './admin-bundles.component';

@Component({
  selector: 'app-manage-bundles',
  standalone: true,
  imports: [AdminBundlesComponent],
  template: `<app-admin-bundles [createOnly]="false"></app-admin-bundles>`
})
export class ManageBundlesComponent {}

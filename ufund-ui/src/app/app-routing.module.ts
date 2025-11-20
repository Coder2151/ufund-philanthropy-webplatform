import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { DashboardComponent } from './dashboard/dashboard.component';
import { NeedsComponent } from './needs/needs.component';
import { NeedDetailComponent } from './need-detail/need-detail.component';

import { LoginComponent } from './login/login.component';
import { AdminComponent } from './admin/admin.component';
import { BasketComponent } from './basket/basket.component';
import { ManagerGuard } from './guards/manager.guard';
import { HelperGuard } from './guards/helper.guard';

/**
 * App routing
 * - Keep wildcard LAST
 * - Standalone components can be referenced directly with `component`
 *   or lazy with `loadComponent` (avoid duplicating the same route both ways).
 */
const routes: Routes = [
  { path: '', redirectTo: '/login', pathMatch: 'full' },

  { path: 'login', component: LoginComponent },
  { path: 'dashboard', component: DashboardComponent },

  { path: 'needs', component: NeedsComponent },
  { path: 'detail/:id', component: NeedDetailComponent },

  { path: 'basket', component: BasketComponent, canActivate: [HelperGuard] },
  { path: 'admin', component: AdminComponent, canActivate: [ManagerGuard] },

  // Manager bundles management page (lazy-load standalone component)
  { path: 'admin/bundles', loadComponent: () => import('./admin-bundles/manage-bundles.component').then(m => m.ManageBundlesComponent), canActivate: [ManagerGuard] },

  // wildcard last
  { path: '**', redirectTo: '/login' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}

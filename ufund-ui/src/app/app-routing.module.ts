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

const routes: Routes = [
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'dashboard', component: DashboardComponent },
  { path: 'needs', component: NeedsComponent },
  { path: 'detail/:name', component: NeedDetailComponent },
  { path: 'basket', component: BasketComponent, canActivate: [HelperGuard] },
  { path: 'admin', component: AdminComponent, canActivate: [ManagerGuard] },
  { path: '**', redirectTo: '/login' },
  // add helper-facing bundles route:
  { path: 'bundles', loadComponent: () => import('./bundles/bundles.component').then(m => m.BundlesComponent) },
  // add a simple basket route:
 { path: 'basket', loadComponent: () => import('./basket/basket.component').then(m => m.BasketComponent) },


];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}

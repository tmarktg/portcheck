import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./login/login-page/login-page.component').then((m) => m.LoginPageComponent),
  },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./dashboard/dashboard-page/dashboard-page.component').then((m) => m.DashboardPageComponent),
  },
  {
    path: 'manifests/new',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./manifests/file-manifest-page/file-manifest-page.component').then(
        (m) => m.FileManifestPageComponent,
      ),
  },
  {
    path: 'manifests/:entryNumber',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./manifests/manifest-detail-page/manifest-detail-page.component').then(
        (m) => m.ManifestDetailPageComponent,
      ),
  },
  {
    path: 'manifests',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./manifests/manifest-list-page/manifest-list-page.component').then(
        (m) => m.ManifestListPageComponent,
      ),
  },
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  { path: '**', redirectTo: 'dashboard' },
];

import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
    { path: '', redirectTo: 'board', pathMatch: 'full' },
    {
        path: 'login',
        loadComponent: () =>
            import('./features/auth/login/login.component').then(m => m.LoginComponent)
    },
    {
        path: 'board',
        loadComponent: () =>
            import('./features/logistics-board/board/board.component').then(m => m.BoardComponent),
        canActivate: [authGuard]
    },
    { path: '**', redirectTo: 'board' }
];

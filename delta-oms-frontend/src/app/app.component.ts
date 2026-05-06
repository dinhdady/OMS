import { Component } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { Observable, filter, map, startWith } from 'rxjs';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent {
  title = 'Delta OMS';
  readonly navItems = [
    { label: 'Dashboard', route: '/dashboard' },
    { label: 'Orders', route: '/orders' },
    { label: 'Customers', route: '/customers' },
    { label: 'Products', route: '/products' },
    { label: 'Reports', route: '/reports' }
  ];

  readonly isLoginPage$: Observable<boolean>;
  sidebarOpen = false;
  sidebarCollapsed = false;

  constructor(private readonly router: Router) {
    this.isLoginPage$ = this.router.events.pipe(
      filter((event): event is NavigationEnd => event instanceof NavigationEnd),
      map(event => event.urlAfterRedirects.startsWith('/login')),
      startWith(this.router.url.startsWith('/login'))
    );
  }

  logout(): void {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    void this.router.navigate(['/login']);
  }
}

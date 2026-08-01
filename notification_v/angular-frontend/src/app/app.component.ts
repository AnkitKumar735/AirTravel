import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, Router, NavigationEnd } from '@angular/router';
import { ToastNotificationComponent } from './shared/components/toast-notification/toast-notification.component';
import { LoadingSpinnerComponent } from './shared/components/loading-spinner/loading-spinner.component';
import { AuthService } from './core/services/auth.service';
import { NavbarComponent } from './shared/components/navbar/navbar.component';
import { FooterComponent } from './shared/components/footer/footer.component';
import { filter } from 'rxjs/operators';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule,
    RouterOutlet,
    ToastNotificationComponent,
    LoadingSpinnerComponent,
  NavbarComponent,
  FooterComponent
  ],
  template: `
    <div class="app-container">
      <app-navbar *ngIf="showNavbar"></app-navbar>
      <!-- Global Loading Spinner -->
      <app-loading-spinner></app-loading-spinner>

      <!-- Toast Notifications -->
      <app-toast-notification></app-toast-notification>

      <!-- Main Application Content -->
  <router-outlet></router-outlet>
  <app-footer *ngIf="showFooter"></app-footer>
    </div>
  `,
  styleUrl: './app.component.scss'
})
export class AppComponent implements OnInit, OnDestroy {
  title = 'Air Travel Management System';
  showNavbar = true;
  showFooter = true;
  private navSub: any;

  constructor(private authService: AuthService, private router: Router) {}

  ngOnInit(): void {
    // Initialize authentication state on app start
    this.evaluateNavbarVisibility(this.router.url);
    this.navSub = this.router.events
      .pipe(filter(e => e instanceof NavigationEnd))
      .subscribe((e: NavigationEnd) => {
        this.evaluateNavbarVisibility(e.urlAfterRedirects || e.url);
      });
  }

  private evaluateNavbarVisibility(url: string) {
    const onLanding = url === '/';
    // Navbar hidden only on landing hero (original design) or keep? requirement earlier wanted navbar visible on auth pages
    this.showNavbar = !onLanding;
    // Avoid duplicate footer on landing (landing page has its own embedded footer)
    this.showFooter = !onLanding;
  }

  ngOnDestroy(): void {
    if (this.navSub) {
      this.navSub.unsubscribe();
    }
  }
}

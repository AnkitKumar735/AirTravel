import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-landing-page',
  standalone: true,
  imports: [CommonModule, RouterModule],
  styleUrls: ['./landing-page.component.scss'],
  template: `
    <section class="landing-wrapper">
      <div class="overlay"></div>

      <!-- Navbar -->
      <nav class="lp-nav">
        <div class="nav-inner">
          <a class="logo" href="#top" (click)="$event.preventDefault(); scrollTo('top')">Air<span>Travel</span></a>
          <div class="auth-buttons">
            <a routerLink="/auth/login" class="btn small ghost">Login</a>
            <a routerLink="/auth/register" class="btn small primary">Register</a>
          </div>
        </div>
      </nav>

      <!-- Hero -->
      <div id="top" class="content hero">
        <h1 class="brand"><span class="accent">Air</span>Travel</h1>
        <p class="tagline">Seamless bookings. Smart management. Elevated experience.</p>
        <div class="scroll-hint" (click)="scrollTo('features')">Explore ↓</div>
      </div>

      <!-- Features Section -->
      <section id="features" class="features-section">
        <h2 class="section-title">Platform Highlights</h2>
        <div class="features-grid">
          <article class="feature-card" *ngFor="let f of features">
            <div class="icon" [innerHTML]="f.icon"></div>
            <h3>{{ f.title }}</h3>
            <p>{{ f.desc }}</p>
          </article>
        </div>
      </section>

      <!-- Testimonials -->
      <section id="testimonials" class="testimonials-section">
        <h2 class="section-title">Happy Customers</h2>
        <div class="testimonials">
          <div class="testimonial" *ngFor="let t of testimonials">
            <p class="message">“{{ t.message }}”</p>
            <div class="person">
              <div class="avatar">{{ t.initials }}</div>
              <div>
                <div class="name">{{ t.name }}</div>
                <div class="role">{{ t.role }}</div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Contact / CTA -->
      <section id="contact" class="cta-section">
        <h2>Ready to take off?</h2>
        <p>Create an account or sign in to manage flights, bookings and more.</p>
        <div class="actions">
          <a routerLink="/auth/register" class="btn primary large">Get Started</a>
          <a routerLink="/auth/login" class="btn outline large">Sign In</a>
        </div>
      </section>

      <!-- Footer -->
      <footer class="footer">
        <div class="footer-inner">
          <div class="brand-foot">AirTravel</div>
          <ul class="foot-links">
            <li><a href="#features" (click)="$event.preventDefault(); scrollTo('features')">Features</a></li>
            <li><a href="#testimonials" (click)="$event.preventDefault(); scrollTo('testimonials')">Testimonials</a></li>
            <li><a href="#contact" (click)="$event.preventDefault(); scrollTo('contact')">Contact</a></li>
          </ul>
          <div class="copy">© {{ year }} AirTravel. All rights reserved.</div>
        </div>
      </footer>
    </section>
  `
})
export class LandingPageComponent {
  year = new Date().getFullYear();

  features = [
    { icon: '✈️', title: 'Smart Scheduling', desc: 'Optimize flight operations with intelligent allocation.' },
    { icon: '🧾', title: 'Unified Bookings', desc: 'Centralize passenger bookings with real-time updates.' },
    { icon: '🔐', title: 'Secure Auth', desc: 'Robust role-based access for admins & passengers.' }
  ];

  testimonials = [
    { name: 'Samantha Lee', role: 'Frequent Flyer', message: 'Booking and managing my trips has never felt this smooth.', initials: 'SL' },
    { name: 'Marcus Chen', role: 'Operations Lead', message: 'The admin tools cut our management overhead dramatically.', initials: 'MC' },
    { name: 'Alisha Patel', role: 'Product Manager', message: 'A clean architecture that scales without fuss.', initials: 'AP' }
  ];

  scrollTo(id: string) {
    const el = document.getElementById(id);
    if (el) {
      el.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  }
}

import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <footer class="app-footer" role="contentinfo">
      <div class="footer-grid">
        <div class="footer-col brand-col">
          <div class="brand-foot" (click)="scrollTop()" title="Back to top">AirTravel</div>
          <p class="tag">Seamless bookings. Smart management.</p>
          <div class="social" aria-label="Social media">
            <a href="#" aria-label="Twitter" rel="noopener" class="social-btn tw"><i class="fab fa-twitter"></i></a>
            <a href="#" aria-label="LinkedIn" rel="noopener" class="social-btn li"><i class="fab fa-linkedin-in"></i></a>
            <a href="#" aria-label="GitHub" rel="noopener" class="social-btn gh"><i class="fab fa-github"></i></a>
          </div>
        </div>

        <nav class="footer-col nav-col" aria-label="Primary">
          <h6>Explore</h6>
            <ul>
              <li><a routerLink="/" fragment="features">Features</a></li>
              <li><a routerLink="/" fragment="testimonials">Testimonials</a></li>
              <li><a routerLink="/" fragment="contact">Contact</a></li>
            </ul>
        </nav>

        <div class="footer-col help-col">
          <h6>Help</h6>
          <ul>
            <li><a href="#" (click)="$event.preventDefault()">Support</a></li>
            <li><a href="#" (click)="$event.preventDefault()">Status</a></li>
            <li><a href="#" (click)="$event.preventDefault()">Docs</a></li>
          </ul>
        </div>

        <div class="footer-col legal-col">
          <h6>Legal</h6>
          <ul>
            <li><a href="#" (click)="$event.preventDefault()">Privacy</a></li>
            <li><a href="#" (click)="$event.preventDefault()">Terms</a></li>
            <li><a href="#" (click)="$event.preventDefault()">Security</a></li>
          </ul>
        </div>
      </div>
      <div class="sub-bar">
        <div class="copy">© {{ year }} AirTravel. All rights reserved.</div>
        <div class="mini-links">
          <a href="#" (click)="$event.preventDefault()">Cookies</a>
          <a href="#" (click)="$event.preventDefault()">Sitemap</a>
        </div>
      </div>
    </footer>
  `,
  styleUrls: ['./footer.component.scss']
})
export class FooterComponent { 
  year = new Date().getFullYear();
  scrollTop(){ window.scrollTo({top:0, behavior:'smooth'}); }
}

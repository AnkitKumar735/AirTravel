import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { RouteService } from '../../../core/services/route.service';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-create-route',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './create-route.component.html',
  styleUrl: './create-route.component.scss'
})
export class CreateRouteComponent implements OnInit {
  routeForm: FormGroup;
  isSubmitting = false;

  constructor(
    private fb: FormBuilder,
    private routeService: RouteService,
    private notificationService: NotificationService,
    private router: Router
  ) {
    this.routeForm = this.fb.group({
      routeCode: ['', [Validators.required, Validators.pattern(/^[A-Z0-9_-]{3,20}$/)]],
      originCity: ['', Validators.required],
      destinationCity: ['', Validators.required],
      originAirport: ['', [Validators.required, Validators.pattern(/^[A-Z]{3}$/)]],
      destinationAirport: ['', [Validators.required, Validators.pattern(/^[A-Z]{3}$/)]],
      distanceKm: ['', [Validators.required, Validators.min(1)]],
      estimatedDurationMinutes: ['', [Validators.required, Validators.min(1)]]
    });
  }

  ngOnInit(): void {
    this.setupFormValidation();
  }

  setupFormValidation(): void {
    // Prevent same origin and destination
    this.routeForm.get('originCity')?.valueChanges.subscribe((origin) => {
      const destination = this.routeForm.get('destinationCity')?.value;
      if (origin && destination && origin.toLowerCase() === destination.toLowerCase()) {
        this.routeForm.get('destinationCity')?.setValue('');
        this.notificationService.showWarning('Destination cannot be the same as origin');
      }
    });

    this.routeForm.get('destinationCity')?.valueChanges.subscribe((destination) => {
      const origin = this.routeForm.get('originCity')?.value;
      if (origin && destination && origin.toLowerCase() === destination.toLowerCase()) {
        this.routeForm.get('destinationCity')?.setValue('');
        this.notificationService.showWarning('Destination cannot be the same as origin');
      }
    });

    // Auto-calculate duration based on distance (estimate: 500 km/h average speed)
    this.routeForm.get('distanceKm')?.valueChanges.subscribe((distance) => {
      if (distance && distance > 0) {
        const estimatedDuration = Math.round(distance / 500 * 60); // Convert to minutes
        this.routeForm.get('estimatedDurationMinutes')?.setValue(estimatedDuration);
      }
    });
  }

  onSubmit(): void {
    if (this.routeForm.valid && !this.isSubmitting) {
      this.isSubmitting = true;

      const routeData = {
        routeCode: this.routeForm.value.routeCode,
        originCity: this.routeForm.value.originCity,
        destinationCity: this.routeForm.value.destinationCity,
        originAirport: this.routeForm.value.originAirport,
        destinationAirport: this.routeForm.value.destinationAirport,
        distanceKm: parseInt(this.routeForm.value.distanceKm),
        estimatedDurationMinutes: parseInt(this.routeForm.value.estimatedDurationMinutes)
      };

      this.routeService.createRoute(routeData).subscribe({
        next: (response) => {
          this.isSubmitting = false;
          if (response.success) {
            this.notificationService.showSuccess('Route created successfully!');
            this.router.navigate(['/admin/routes/manage']);
          } else {
            this.notificationService.showError(response.message || 'Failed to create route');
          }
        },
        error: (error) => {
          this.isSubmitting = false;
          console.error('Error creating route:', error);
          this.notificationService.showError('Error creating route. Please try again.');
        }
      });
    }
  }

  resetForm(): void {
    this.routeForm.reset();
    this.notificationService.showInfo('Form has been reset');
  }

  goBack(): void {
    this.router.navigate(['/admin/routes/manage']);
  }

  // Form getters
  get routeCode() { return this.routeForm.get('routeCode'); }
  get originCity() { return this.routeForm.get('originCity'); }
  get destinationCity() { return this.routeForm.get('destinationCity'); }
  get originAirport() { return this.routeForm.get('originAirport'); }
  get destinationAirport() { return this.routeForm.get('destinationAirport'); }
  get distanceKm() { return this.routeForm.get('distanceKm'); }
  get estimatedDurationMinutes() { return this.routeForm.get('estimatedDurationMinutes'); }
}

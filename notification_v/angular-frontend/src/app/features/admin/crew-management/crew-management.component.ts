import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { CrewService, CreateCrewRequest } from '../../../core/services/crew.service';
import { NotificationService } from '../../../core/services/notification.service';
import { Crew, CrewStatus, CrewPosition } from '../../../core/models/common.model';

@Component({
  selector: 'app-crew-management',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './crew-management.component.html',
  styleUrl: './crew-management.component.scss'
})
export class CrewManagementComponent implements OnInit {
  crewMembers: Crew[] = [];
  loading = false;
  isSubmitting = false;
  showCreateForm = false;
  showEditModal = false;
  showDeleteModal = false;
  editModel: any = null;
  savingEdit = false;
  statusMenuFor: number | null = null;
  updatingStatus = false;
  deletingCrew: number | null = null;
  crewToDelete: Crew | null = null;

  crewForm: FormGroup;

  // Available positions for dropdown
  positions: CrewPosition[] = [CrewPosition.PILOT, CrewPosition.CO_PILOT, CrewPosition.FLIGHT_ATTENDANT];

  constructor(
    private crewService: CrewService,
    private notificationService: NotificationService,
    private router: Router,
    private fb: FormBuilder
  ) {
    this.crewForm = this.fb.group({
      crewCode: ['', [Validators.required, Validators.pattern(/^[A-Z0-9_-]{3,20}$/)]],
      name: ['', Validators.required],
      position: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.loadCrewMembers();
  }

  loadCrewMembers(): void {
    this.loading = true;
    this.crewService.getAllCrew(0, 100).subscribe({
      next: (response) => {
        this.loading = false;
        if (response.success && response.data) {
          this.crewMembers = response.data.content || [];
        }
      },
      error: (error) => {
        this.loading = false;
        console.error('Error loading crew:', error);
        this.notificationService.showError('Failed to load crew members');
      }
    });
  }

  toggleCreate(): void {
    this.showCreateForm = !this.showCreateForm;
    if (this.showCreateForm) {
      this.crewForm.reset();
    }
  }

  cancelCreate(): void {
    this.showCreateForm = false;
    this.crewForm.reset();
  }

  onSubmit(): void {
    if (this.crewForm.valid && !this.isSubmitting) {
      this.isSubmitting = true;
      const crewData: CreateCrewRequest = {
        crewCode: this.crewForm.value.crewCode,
        name: this.crewForm.value.name,
        position: this.crewForm.value.position as CrewPosition
      };

      this.crewService.createCrew(crewData).subscribe({
        next: (response) => {
          this.isSubmitting = false;
          if (response.success) {
            this.notificationService.showSuccess('Crew member created successfully');
            this.loadCrewMembers();
            this.cancelCreate();
          } else {
            this.notificationService.showError(response.message || 'Failed to create crew member');
          }
        },
        error: (error) => {
          this.isSubmitting = false;
          console.error('Error creating crew:', error);
          this.notificationService.showError('Failed to create crew member');
        }
      });
    }
  }

  reload(): void {
    this.loadCrewMembers();
    this.notificationService.showSuccess('Crew data refreshed');
  }

  openEdit(crew: Crew): void {
    this.editModel = { ...crew };
    this.showEditModal = true;
    this.statusMenuFor = null;
  }

  closeEdit(): void {
    if (this.savingEdit) return;
    this.showEditModal = false;
    this.editModel = null;
  }

  saveEdit(): void {
    if (!this.editModel || this.savingEdit) return;

    this.savingEdit = true;
    const updateData = {
      crewCode: this.editModel.crewCode,
      name: this.editModel.name,
      position: this.editModel.position
    };

    this.crewService.updateCrew(this.editModel.crewId, updateData).subscribe({
      next: (response) => {
        this.savingEdit = false;
        if (response.success) {
          this.notificationService.showSuccess('Crew member updated successfully');
          this.loadCrewMembers();
          this.closeEdit();
        } else {
          this.notificationService.showError(response.message || 'Failed to update crew member');
        }
      },
      error: (error) => {
        this.savingEdit = false;
        console.error('Error updating crew:', error);
        this.notificationService.showError('Failed to update crew member');
      }
    });
  }

  confirmDelete(crew: Crew): void {
    // Check if crew member is assigned - prevent deletion
    if (crew.status === CrewStatus.ASSIGNED) {
      this.notificationService.showError('Cannot delete crew member: They are currently assigned to flights. Please change their status to AVAILABLE first.');
      return;
    }

    this.crewToDelete = crew;
    this.showDeleteModal = true;
    this.statusMenuFor = null;
  }

  cancelDelete(): void {
    this.showDeleteModal = false;
    this.crewToDelete = null;
  }

  deleteCrew(): void {
    if (!this.crewToDelete) return;

    const crewToDelete = this.crewToDelete;
    this.deletingCrew = crewToDelete.crewId;

    // Close modal immediately to prevent multiple clicks
    this.showDeleteModal = false;
    this.crewToDelete = null;

    console.log('=== DELETING CREW MEMBER ===');
    console.log('Crew ID:', crewToDelete.crewId);
    console.log('Crew Name:', crewToDelete.name);
    console.log('Crew Status:', crewToDelete.status);

    // Double-check status before deletion (safety check)
    if (crewToDelete.status === CrewStatus.ASSIGNED) {
      this.deletingCrew = null;
      this.notificationService.showError('Cannot delete crew member: They are currently assigned to flights.');
      return;
    }

    // Proceed with deletion
    this.crewService.deleteCrew(crewToDelete.crewId).subscribe({
      next: (response) => {
        this.deletingCrew = null;
        if (response.success) {
          this.notificationService.showSuccess(`Crew member ${crewToDelete.name} deleted successfully.`);
          this.loadCrewMembers(); // Refresh the list
        } else {
          this.notificationService.showError(response.message || 'Failed to delete crew member.');
        }
      },
      error: (error) => {
        this.deletingCrew = null;
        console.error('Error deleting crew member:', error);

        if (error.status === 400) {
          // Backend validation error - likely crew is assigned
          this.notificationService.showError('Cannot delete crew member: They may be assigned to flights or there are constraints preventing deletion.');
        } else if (error.status === 403) {
          this.notificationService.showError('Access denied: You do not have permission to delete crew members.');
        } else {
          this.notificationService.showError('Failed to delete crew member. Please try again.');
        }
      }
    });
  }

  openStatusMenu(crew: Crew): void {
    this.statusMenuFor = this.statusMenuFor === crew.crewId ? null : crew.crewId;
  }

  changeStatus(crew: Crew, newStatus: string): void {
    // If trying to change status to AVAILABLE from ASSIGNED, check if crew is assigned to active flights
    if (newStatus === 'AVAILABLE' && crew.status === 'ASSIGNED') {
      this.updatingStatus = true;
      this.statusMenuFor = null;

      this.crewService.isCrewAssignedToActiveFlights(crew.crewId).subscribe({
        next: (assignmentCheck) => {
          if (assignmentCheck.assigned) {
            this.updatingStatus = false;
            const flightCount = assignmentCheck.flightDetails?.length || 0;
            const flightText = flightCount === 1 ? 'flight' : 'flights';
            this.notificationService.showError(
              `Cannot make crew member available: They are assigned to ${flightCount} active ${flightText}. ` +
              'The crew member can only be made available when the flight(s) are cancelled or deleted.'
            );
            return;
          }

          // If not assigned to active flights, proceed with status change
          this.performStatusUpdate(crew, newStatus);
        },
        error: (error) => {
          this.updatingStatus = false;
          console.error('Error checking crew assignments:', error);
          this.notificationService.showError('Failed to verify crew assignments. Please try again.');
        }
      });
    } else {
      // For all other status changes, proceed normally
      this.updatingStatus = true;
      this.statusMenuFor = null;
      this.performStatusUpdate(crew, newStatus);
    }
  }

  private performStatusUpdate(crew: Crew, newStatus: string): void {
    // Use the specific updateCrewStatus method instead of generic updateCrew
    this.crewService.updateCrewStatus(crew.crewId, newStatus as CrewStatus).subscribe({
      next: (response) => {
        this.updatingStatus = false;
        if (response.success) {
          this.notificationService.showSuccess(`Crew status updated to ${newStatus}`);
          this.loadCrewMembers();
        } else {
          this.notificationService.showError(response.message || 'Failed to update status');
        }
      },
      error: (error) => {
        this.updatingStatus = false;
        console.error('Error updating status:', error);
        this.notificationService.showError('Failed to update crew status');
      }
    });
  }

  closeModals(): void {
    if (!this.savingEdit) {
      this.showEditModal = false;
      this.showDeleteModal = false;
      this.editModel = null;
      this.crewToDelete = null;
    }
  }

  closeStatusMenu(): void {
    this.statusMenuFor = null;
  }

  getCrewByStatus(status: CrewStatus): Crew[] {
    return this.crewMembers.filter(crew => crew.status === status);
  }

  getStatusClass(status: CrewStatus): string {
    switch (status) {
      case CrewStatus.AVAILABLE:
        return 'status-available';
      case CrewStatus.ASSIGNED:
        return 'status-assigned';
      case CrewStatus.UNAVAILABLE:
        return 'status-unavailable';
      default:
        return 'status-unknown';
    }
  }

  trackByCrewId(index: number, crew: Crew): number {
    return crew.crewId;
  }

  formatDate(dateString: string): string {
    if (!dateString) return 'N/A';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-IN', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  }

  goBack(): void {
    this.router.navigate(['/admin/dashboard']);
  }

  // Form getters for validation
  get crewCode() { return this.crewForm.get('crewCode'); }
  get name() { return this.crewForm.get('name'); }
  get position() { return this.crewForm.get('position'); }
}

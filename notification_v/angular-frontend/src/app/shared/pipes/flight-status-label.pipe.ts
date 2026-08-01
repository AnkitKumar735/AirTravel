import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'flightStatusLabel', pure: true })
export class FlightStatusLabelPipe implements PipeTransform {
  transform(status: string): string {
    switch (status) {
      case 'SCHEDULED': return 'Scheduled';
      case 'DEPARTED': return 'Departed';
      case 'CANCELLED': return 'Cancelled';
      case 'DELAYED': return 'Delayed';
      default: return status;
    }
  }
}

import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'flightDuration', pure: true })
export class FlightDurationPipe implements PipeTransform {
  transform(departure: string, arrival: string): string {
    if (!departure || !arrival) return '';
    const dep = new Date(departure);
    const arr = new Date(arrival);
    const diffMs = arr.getTime() - dep.getTime();
    if (isNaN(diffMs) || diffMs < 0) return '';
    const hours = Math.floor(diffMs / (1000 * 60 * 60));
    const minutes = Math.floor((diffMs % (1000 * 60 * 60)) / (1000 * 60));
    return `${hours}h ${minutes}m`;
  }
}


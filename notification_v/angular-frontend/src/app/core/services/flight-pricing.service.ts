import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class FlightPricingService {
  private readonly STORAGE_KEY = 'flight_pricing_data';

  // Store pricing data when flight is created
  storePricingData(flightId: number, pricingData: any): void {
    try {
      const stored = JSON.parse(localStorage.getItem(this.STORAGE_KEY) || '{}');
      stored[flightId] = {
        economyPrice: pricingData.economyPrice || 0,
        businessPrice: pricingData.businessPrice || 0,
        firstClassPrice: pricingData.firstClassPrice || 0,
        economySeats: pricingData.economySeats || 0,
        businessSeats: pricingData.businessSeats || 0,
        firstClassSeats: pricingData.firstClassSeats || 0,
        timestamp: new Date().toISOString()
      };
      localStorage.setItem(this.STORAGE_KEY, JSON.stringify(stored));
      console.log('✅ Stored pricing data for flight', flightId, ':', stored[flightId]);
    } catch (error) {
      console.error('Error storing pricing data:', error);
    }
  }

  // Get stored pricing data
  getStoredPricingData(flightId: number): any {
    try {
      const stored = JSON.parse(localStorage.getItem(this.STORAGE_KEY) || '{}');
      const data = stored[flightId];
      if (data) {
        console.log('📦 Retrieved stored pricing data for flight', flightId, ':', data);
        return data;
      }
      console.log('❌ No stored pricing data found for flight', flightId);
      return {};
    } catch (error) {
      console.error('Error getting stored pricing data:', error);
      return {};
    }
  }

  // Apply stored pricing data to flight object
  enhanceFlightWithStoredPricing(flight: any): any {
    const storedData = this.getStoredPricingData(flight.flightId);
    if (storedData && Object.keys(storedData).length > 0) {
      console.log('🔧 Enhancing flight with stored pricing data');
      return {
        ...flight,
        businessPrice: storedData.businessPrice || flight.businessPrice || 0,
        firstClassPrice: storedData.firstClassPrice || flight.firstClassPrice || 0,
        economySeats: storedData.economySeats || flight.economySeats || 0,
        businessSeats: storedData.businessSeats || flight.businessSeats || 0,
        firstClassSeats: storedData.firstClassSeats || flight.firstClassSeats || 0
      };
    }
    return flight;
  }
}

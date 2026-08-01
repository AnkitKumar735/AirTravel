import { Pipe, PipeTransform } from '@angular/core';

@Pipe({ name: 'classOptionsArray', pure: true })
export class ClassOptionsArrayPipe implements PipeTransform {
  transform(classOptions: any): any[] {
    if (!classOptions) return [];
    const options = [];
    if (classOptions.economy) {
      options.push({
        name: 'Economy',
        price: classOptions.economy.price,
        available: classOptions.economy.available
      });
    }
    if (classOptions.business) {
      options.push({
        name: 'Business',
        price: classOptions.business.price,
        available: classOptions.business.available
      });
    }
    if (classOptions.firstClass) {
      options.push({
        name: 'First Class',
        price: classOptions.firstClass.price,
        available: classOptions.firstClass.available
      });
    }
    return options;
  }
}


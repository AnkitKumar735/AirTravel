import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { map, catchError } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class DevAuthService {
  constructor(private http: HttpClient) {}

  // Create a test admin session for development
  createTestAdminSession(): void {
    const testAdminPayload = {
      sub: 'admin@test.com',
      userId: 1,
      email: 'admin@test.com',
      firstName: 'Test',
      lastName: 'Admin',
      role: 'ADMIN',
      authorities: ['ADMIN'],
      iat: Math.floor(Date.now() / 1000),
      exp: Math.floor(Date.now() / 1000) + (24 * 60 * 60) // 24 hours
    };

    // Create a mock JWT token for development
    const header = btoa(JSON.stringify({ alg: 'HS256', typ: 'JWT' }));
    const payload = btoa(JSON.stringify(testAdminPayload));
    const signature = 'dev_test_signature';
    const testToken = `${header}.${payload}.${signature}`;

    // Store the token
    localStorage.setItem('access_token', testToken);
    localStorage.setItem('jwt_token', testToken);

    console.log('✅ Test Admin Session Created');
    console.log('Token stored in localStorage');
    console.log('User Role: ADMIN');
    console.log('Token expires in 24 hours');
  }

  // Check if user has valid admin token
  isValidAdmin(): boolean {
    const token = localStorage.getItem('access_token') || localStorage.getItem('jwt_token');

    if (!token) {
      console.log('❌ No token found');
      return false;
    }

    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      const currentTime = Date.now() / 1000;

      if (payload.exp <= currentTime) {
        console.log('❌ Token expired');
        return false;
      }

      const userRole = payload.role || payload.authorities?.[0];
      if (userRole !== 'ADMIN') {
        console.log('❌ User is not admin:', userRole);
        return false;
      }

      console.log('✅ Valid admin token found');
      return true;
    } catch (error) {
      console.log('❌ Invalid token format:', error);
      return false;
    }
  }

  // Clear test session
  clearTestSession(): void {
    localStorage.removeItem('access_token');
    localStorage.removeItem('jwt_token');
    console.log('🗑️ Test session cleared');
  }

  // Login with backend (if available)
  loginAdmin(email: string = 'admin@test.com', password: string = 'admin123'): Observable<any> {
    return this.http.post<any>('http://localhost:8081/api/auth/login', {
      email,
      password
    }).pipe(
      map(response => {
        if (response.token) {
          localStorage.setItem('access_token', response.token);
          localStorage.setItem('jwt_token', response.token);
          console.log('✅ Logged in with backend');
          return { success: true, message: 'Logged in successfully' };
        }
        return response;
      }),
      catchError(error => {
        console.warn('Backend login failed, using test session:', error);
        this.createTestAdminSession();
        return of({ success: true, message: 'Using test admin session' });
      })
    );
  }
}

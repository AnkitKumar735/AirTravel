import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject, throwError } from 'rxjs';
import { map, tap, catchError, distinctUntilChanged } from 'rxjs/operators';
import { Router } from '@angular/router';
import { jwtDecode } from 'jwt-decode';
import { environment } from '../../../environments/environment';
import {
  LoginRequest,
  RegisterRequest,
  AuthResponse,
  User,
  RefreshTokenRequest,
  ProfileUpdateRequest,
  UserRole,
  UserStatus
} from '../models/user.model';
import { ApiResponse } from '../models/api-response.model';
import { NotificationService } from './notification.service';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private currentUserSubject = new BehaviorSubject<User | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable().pipe(distinctUntilChanged());

  private isAuthenticatedSubject = new BehaviorSubject<boolean>(false);
  public isAuthenticated$ = this.isAuthenticatedSubject.asObservable().pipe(distinctUntilChanged());

  private tokenRefreshTimer: any;
  private isInitialized = false; // Guard to prevent multiple initializations

  constructor(
    private http: HttpClient,
    private router: Router,
    private notificationService: NotificationService
  ) {
    // Only initialize once to prevent infinite loops
    if (!this.isInitialized) {
      this.initializeAuth();
      this.isInitialized = true;
    }
  }

  private initializeAuth(): void {
    const token = this.getToken();
    if (token) {
      if (this.isTokenValid(token)) {
        const user = this.getUserFromToken(token) || this.restoreUserFromStorage();
        if (user) {
          if (!this.currentUserSubject.value || this.currentUserSubject.value.id !== user.id) {
            this.currentUserSubject.next(user);
          }
          if (!this.isAuthenticatedSubject.value) {
            this.isAuthenticatedSubject.next(true);
          }
          this.scheduleTokenRefresh();
        }
      } else {
        const refresh = this.getRefreshToken();
        if (refresh) {
          this.refreshToken().subscribe({
            next: () => {},
            error: () => { this.clearTokensQuietly(); }
          });
        } else {
          // Do NOT immediately clear tokens; treat as soft-expired and schedule a short retry
          const fallbackUser = this.restoreUserFromStorage() || this.getUserFromToken(token);
          if (fallbackUser) {
            this.currentUserSubject.next(fallbackUser);
            this.isAuthenticatedSubject.next(true);
            // Schedule a quick re-validation in 60s
            setTimeout(() => this.scheduleTokenRefresh(), 60000);
          } else {
            this.clearTokensQuietly();
          }
        }
      }
    } else {
      this.restoreUserFromStorage();
    }
  }

  /**
   * Public, idempotent helper used by guards/components to eagerly restore a session
   * when a hard reload occurs and the BehaviorSubjects haven't been updated yet.
   * Returns true if a valid session was (or is) now active.
   */
  public resumeSessionIfPossible(): boolean {
    // Fast path: already authenticated
    if (this.isAuthenticatedSubject.value && this.currentUserSubject.value) {
      return true;
    }
    const token = this.getToken();
    if (!token) return false;
    if (!this.isTokenValid(token)) {
      return false; // invalid / expired token — let normal flow handle redirect
    }
    // Try to obtain user from existing subject / storage / token
    const existing = this.currentUserSubject.value;
    let user = existing || this.restoreUserFromStorage() || this.getUserFromToken(token);
    if (!user) {
      return false; // cannot reconstruct user, bail
    }
    // Update state (idempotent)
    if (!existing || existing.id !== user.id) {
      this.currentUserSubject.next(user);
    }
    if (!this.isAuthenticatedSubject.value) {
      this.isAuthenticatedSubject.next(true);
    }
    // Ensure a refresh is scheduled (avoid duplicate timers)
    this.scheduleTokenRefresh();
    return true;
  }

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http.post<any>(`${environment.authService}/login`, credentials)
      .pipe(
        map(response => {
          // Transform backend LoginResponse to frontend AuthResponse format
          console.log('Backend login response:', response);
          const transformedResponse: AuthResponse = {
            success: true,
            accessToken: response.token,
            refreshToken: response.refreshToken,
            tokenType: response.tokenType || 'Bearer',
            expiresIn: response.expiresIn || 86400,
            user: {
              id: response.userId,
              email: response.email,
              firstName: response.firstName,
              lastName: response.lastName,
              phone: response.phone || '',
              role: response.role as UserRole,
              status: UserStatus.ACTIVE,
              createdAt: new Date().toISOString()
            }
          };
          console.log('Transformed response:', transformedResponse);
          return transformedResponse;
        }),
        tap(response => {
          if (response.success && response.accessToken) {
            console.log('Handling auth success with user role:', response.user.role);
            this.handleAuthSuccess(response);
          }
        }),
        catchError(error => {
          console.error('Login error:', error);
          return throwError(() => error);
        })
      );
  }

  register(userData: RegisterRequest): Observable<ApiResponse> {
    // Ensure phoneNumber is properly set for backend compatibility
    const registrationData = {
      ...userData,
      phoneNumber: userData.phoneNumber || userData.phone || '', // Backend expects phoneNumber
      role: userData.role // Ensure role is explicitly passed
    };

    console.log('Sending registration data:', registrationData);

    return this.http.post<ApiResponse>(`${environment.authService}/register`, registrationData, {
      headers: {
        'Content-Type': 'application/json'
      }
    })
      .pipe(
        tap(response => {
          // Handle successful registration
          if (response.success) {
            console.log('Registration successful:', response.message);
          }
        }),
        catchError(error => {
          console.error('Registration error:', error);

          // Handle CORS and network errors more gracefully
          if (error.status === 0) {
            // This often indicates a CORS or network issue
            // But if data is being saved, it means the request is actually succeeding
            // Let's check if it's just a CORS header issue
            return throwError(() => ({
              ...error,
              userFriendlyMessage: 'Registration may have succeeded despite connection error. Please try logging in.'
            }));
          }

          return throwError(() => error);
        })
      );
  }

  refreshToken(): Observable<AuthResponse> {
    const refreshToken = this.getRefreshToken();
    if (!refreshToken) {
      return throwError(() => new Error('No refresh token available'));
    }

    const request: RefreshTokenRequest = { refreshToken };

    return this.http.post<AuthResponse>(`${environment.authService}/refresh-token`, request)
      .pipe(
        tap(response => {
          if (response.success && response.accessToken) {
            this.handleAuthSuccess(response);
          }
        }),
        catchError(error => {
          console.error('Token refresh error:', error);
          this.logout();
          return throwError(() => error);
        })
      );
  }

  getProfile(): Observable<User> {
    return this.http.get<ApiResponse<User>>(`${environment.authService}/profile`)
      .pipe(
        map(response => response.data!),
        tap(user => this.currentUserSubject.next(user)),
        catchError(error => {
          console.error('Get profile error:', error);
          return throwError(() => error);
        })
      );
  }

  updateCurrentUser(updatedUser: Partial<User>): void {
    const currentUser = this.currentUserSubject.value;
    if (currentUser) {
      const mergedUser = { ...currentUser, ...updatedUser };
      this.currentUserSubject.next(mergedUser);

      // Update localStorage with the new user data
      localStorage.setItem('currentUser', JSON.stringify(mergedUser));
    }
  }

  updateProfile(profileData: ProfileUpdateRequest): Observable<ApiResponse<User>> {
    return this.http.put<ApiResponse<User>>(`${environment.authService}/profile`, profileData).pipe(
      tap((response: ApiResponse<User>) => {
        if (response.success && response.data) {
          this.updateCurrentUser(response.data);
        }
      }),
      catchError((error: any) => {
        console.error('Profile update error:', error);
        return throwError(() => error);
      })
    );
  }

  logout(): void {
    // For JWT tokens, we only need to clear the frontend session
    // JWT tokens are stateless, so no backend call is required
    console.log('Logging out - clearing local session');
    this.performLocalLogout();
  }

  private performLocalLogout(): void {
    this.clearTokens();
    this.clearTokenRefreshTimer();
    this.currentUserSubject.next(null);
    this.isAuthenticatedSubject.next(false);
    this.router.navigate(['/auth/login']);
    this.notificationService.showSuccess('Logout successful'); // Show logout success message
  }

  private restoreUserFromStorage(): User | null {
    try {
      const raw = localStorage.getItem('currentUser');
      if (!raw) return null;
      const parsed = JSON.parse(raw);
      if (parsed && parsed.id) {
        // emit if not already
        if (!this.currentUserSubject.value) {
          this.currentUserSubject.next(parsed);
        }
        return parsed as User;
      }
      return null;
    } catch { return null; }
  }

  private handleAuthSuccess(response: AuthResponse): void {
    console.log('Handling auth success:', response);

    this.setToken(response.accessToken);
    this.setRefreshToken(response.refreshToken);
    this.currentUserSubject.next(response.user);
    // Persist user for reload resilience
    try { localStorage.setItem('currentUser', JSON.stringify(response.user)); } catch {}
    this.isAuthenticatedSubject.next(true);

    // Debug: Check JWT token content
    try {
      const decodedToken = jwtDecode(response.accessToken);
      console.log('JWT Token decoded:', decodedToken);
      console.log('User role from token:', (decodedToken as any).role);
    } catch (error) {
      console.error('Error decoding JWT token:', error);
    }

    this.scheduleTokenRefresh();

    // Check for return URL or pending booking first
    const returnUrl = localStorage.getItem('returnUrl');
    const pendingBooking = localStorage.getItem('pendingBooking');

    if (returnUrl && response.user.role === UserRole.PASSENGER) {
      // Clear the stored return URL
      localStorage.removeItem('returnUrl');

      // If it's a booking URL, restore the booking parameters
      if (pendingBooking && returnUrl.includes('book-flight')) {
        const bookingData = JSON.parse(pendingBooking);
        localStorage.removeItem('pendingBooking');

        // Navigate to booking page with parameters
        this.router.navigate(['/passenger/book-flight'], {
          queryParams: {
            flightId: bookingData.flightId,
            passengers: bookingData.passengers,
            travelClass: bookingData.travelClass
          }
        });
        return;
      } else {
        // Navigate to the stored return URL
        this.router.navigateByUrl(returnUrl);
        return;
      }
    }

    // Navigate based on user role (default behavior)
    console.log('Navigating based on role:', response.user.role);
    this.navigateByRole(response.user.role);
  }

  private navigateByRole(role: UserRole): void {
    console.log('NavigateByRole called with:', role);

    // Add a small delay to ensure the UI is ready for navigation
    setTimeout(() => {
      switch (role) {
        case UserRole.ADMIN:
          console.log('Navigating to admin dashboard');
          this.router.navigate(['/admin/dashboard']);
          break;
        case UserRole.PASSENGER:
          console.log('Navigating to passenger dashboard');
          this.router.navigate(['/passenger/dashboard']);
          break;
        case UserRole.STAFF:
          console.log('Navigating to staff dashboard');
          this.router.navigate(['/staff/dashboard']);
          break;
        default:
          console.log('Unknown role, navigating to default route');
          this.router.navigate(['/']);
          break;
      }
    }, 100);
  }

  private scheduleTokenRefresh(): void {
    this.clearTokenRefreshTimer();

    const token = this.getToken();
    if (!token) return;

    try {
      const decoded: any = jwtDecode(token);
      const expiryTime = decoded.exp * 1000; // Convert to ms
      const currentTime = Date.now();
      const buffer = (environment.tokenExpiryBuffer || 300000); // 5 min default
      const timeUntilRefresh = expiryTime - currentTime - buffer;

      if (timeUntilRefresh > 0) {
        this.tokenRefreshTimer = setTimeout(() => {
          this.refreshToken().subscribe({
            error: () => this.logout()
          });
        }, timeUntilRefresh);
      } else {
        // Token within buffer or expired; attempt immediate refresh if possible
        if (this.getRefreshToken()) {
          this.refreshToken().subscribe({
            error: () => this.logout()
          });
        } else {
          this.logout();
        }
      }
    } catch (error) {
      console.error('Error scheduling token refresh:', error);
      // Attempt safe refresh fallback
      if (this.getRefreshToken()) {
        this.refreshToken().subscribe({ error: () => this.logout() });
      } else {
        this.logout();
      }
    }
  }

  private clearTokenRefreshTimer(): void {
    if (this.tokenRefreshTimer) {
      clearTimeout(this.tokenRefreshTimer);
      this.tokenRefreshTimer = null;
    }
  }

  private isTokenValid(token: string): boolean {
    try {
      const decoded: any = jwtDecode(token);
      if (!decoded || !decoded.exp) {
        // If no exp claim present, optimistically treat as valid for current session
        return true;
      }
      const currentTime = Date.now() / 1000;
      const skew = 30; // 30s clock skew tolerance
      return (decoded.exp + skew) > currentTime;
    } catch {
      // On decode failure, assume valid to avoid premature logout (API responses will enforce auth if really invalid)
      return true;
    }
  }

  private getUserFromToken(token: string): User | null {
    try {
      const decoded: any = jwtDecode(token);
      return {
        id: decoded.userId || decoded.sub,
        email: decoded.email || decoded.sub,
        firstName: decoded.firstName || '',
        lastName: decoded.lastName || '',
        phone: decoded.phone || '',
        role: decoded.role || UserRole.PASSENGER,
        status: decoded.status || UserStatus.ACTIVE,
        createdAt: decoded.iat ? new Date(decoded.iat * 1000).toISOString() : new Date().toISOString()
      } as User;
    } catch {
      return null;
    }
  }

  // Token management methods
  getToken(): string | null {
    return localStorage.getItem(environment.jwtTokenKey || 'access_token') ||
           localStorage.getItem('access_token') ||
           localStorage.getItem('jwt_token');
  }

  private setToken(token: string): void {
    localStorage.setItem(environment.jwtTokenKey || 'access_token', token);
    localStorage.setItem('access_token', token);
    localStorage.setItem('jwt_token', token);
  }

  getRefreshToken(): string | null {
    return localStorage.getItem(environment.refreshTokenKey || 'refresh_token');
  }

  private setRefreshToken(token: string): void {
    localStorage.setItem(environment.refreshTokenKey || 'refresh_token', token);
  }

  private clearTokens(): void {
    // Clear all possible token keys to ensure complete logout
    localStorage.removeItem(environment.jwtTokenKey || 'access_token');
    localStorage.removeItem(environment.refreshTokenKey || 'refresh_token');
    localStorage.removeItem('access_token');
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('refresh_token');

    // Clear any user-related data that might be cached
    localStorage.removeItem('currentUser');
    localStorage.removeItem('userRole');

    // Clear session storage as well in case tokens are stored there
    sessionStorage.removeItem('access_token');
    sessionStorage.removeItem('jwt_token');
    sessionStorage.removeItem('refresh_token');
    sessionStorage.removeItem('currentUser');
  }

  // Clear tokens quietly without navigation
  private clearTokensQuietly(): void {
    localStorage.removeItem(environment.jwtTokenKey || 'access_token');
    localStorage.removeItem(environment.refreshTokenKey || 'refresh_token');
    localStorage.removeItem('access_token');
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('refresh_token');

    sessionStorage.removeItem('access_token');
    sessionStorage.removeItem('jwt_token');
    sessionStorage.removeItem('refresh_token');
    sessionStorage.removeItem('currentUser');
  }

  // Role checking methods
  hasRole(role: UserRole): boolean {
    const currentUser = this.currentUserSubject.value;
    return currentUser?.role === role;
  }

  isAdmin(): boolean {
    return this.hasRole(UserRole.ADMIN);
  }

  isPassenger(): boolean {
    return this.hasRole(UserRole.PASSENGER);
  }

  isStaff(): boolean {
    return this.hasRole(UserRole.STAFF);
  }

  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }

  getCurrentUserId(): number | null {
    return this.currentUserSubject.value?.id || null;
  }

  // Check if user is authenticated
  isAuthenticated(): boolean {
    return this.isAuthenticatedSubject.value;
  }

  // Get user permissions from token
  getUserPermissions(): string[] {
    const token = this.getToken();
    if (!token) return [];

    try {
      const decoded: any = jwtDecode(token);
      return decoded.permissions || [];
    } catch {
      return [];
    }
  }

  // Check if user has specific permission
  hasPermission(permission: string): boolean {
    const permissions = this.getUserPermissions();
    return permissions.includes(permission);
  }
}

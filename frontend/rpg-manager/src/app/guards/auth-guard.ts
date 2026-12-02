import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Authentication } from '../services/authentication';

export const authGuard: CanActivateFn = async (route, state) => {
  var authService = inject(Authentication);
  var router = inject(Router);

  // Google returns to the app before the backend exchange may have finished.
  // Wait for OAuth callback processing before checking the app's access token.
  await authService.initialize();
  const isLogedIn = authService.isLoggedIn;

  if(!isLogedIn){
    console.log("User is not logged in, redirecting to login page.");
    return router.createUrlTree(['/login']);
  }
  console.log("User is logged in, allowing access to the route.");
  return true;
};

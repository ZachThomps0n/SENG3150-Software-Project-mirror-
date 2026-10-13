describe('Google Login (frontend flow)', () => {

  // Cypress (frontend, positive): clicking the stubbed Google button
  // invokes the REAL handleGoogleCredentialResponse in LoginView.vue,
  // exercising the actual success path - axios POST, localStorage writes,
  // store updates, and redirect to /dashboard.
  it('logs in successfully and redirects to dashboard', () => {
  cy.buildFakeToken().then((fakeToken) => {
    cy.intercept('POST', 'http://localhost:8080/api/auth/google', {
      statusCode: 200,
      body: { token: fakeToken, userId: 1 }
    }).as('googleLoginRequest');

    cy.intercept('GET', 'http://localhost:8080/api/dashconfig*', {
      statusCode: 200,
      body: { courseList: [] }
    });
    cy.intercept('GET', 'http://localhost:8080/api/allUserFiles*', {
      statusCode: 200,
      body: { usersContent: [] }
    });

    cy.visitWithGoogleStub('http://localhost:5173/login');

    cy.get('#googleBtn').should('exist');
    cy.get('#fake-google-btn').click();

    cy.wait('@googleLoginRequest');
    cy.url().should('include', '/dashboard');
  });
});

  // Cypress (frontend, negative): a 401 response exercises the SPECIFIC
  // "session expired" branch in handleGoogleCredentialResponse's catch
  // block, which clears stored user data and shows a distinct message
  // from a generic failure.
  it('shows a session-expired message on a 401 response', () => {
    cy.intercept('POST', 'http://localhost:8080/api/auth/google', {
      statusCode: 401,
    }).as('googleLoginUnauthorized');

    cy.visitWithGoogleStub('http://localhost:5173/login');
    cy.get('#fake-google-btn').click();

    cy.wait('@googleLoginUnauthorized');
    cy.contains('Session expired. Please sign in again.').should('exist');
  });

  // Cypress (frontend, negative): a 500 response exercises the generic
  // "else" branch of the same catch block - confirming non-401/403
  // failures show a different, generic error message.
  it('shows a generic failure message on a server error', () => {
    cy.intercept('POST', 'http://localhost:8080/api/auth/google', {
      statusCode: 500,
    }).as('googleLoginServerError');

    cy.visitWithGoogleStub('http://localhost:5173/login');
    cy.get('#fake-google-btn').click();

    cy.wait('@googleLoginServerError');
    cy.contains(/failed to login/i).should('exist');
  });

  // Cypress (frontend, negative): window.google is deliberately left
  // unstubbed, so waitForGoogleScript()'s retry loop (20 attempts, 300ms
  // apart) exhausts naturally, confirming the fallback error message
  // eventually appears for a real user whose Google script fails to load.
  it('shows an error if the Google script never loads', () => {
    // Force the real GSI script request to fail, so window.google is
    // never set and waitForGoogleScript()'s retries genuinely exhaust -
    // this can't rely on the environment's real network access failing.
    cy.intercept('GET', 'https://accounts.google.com/gsi/client*', {
      forceNetworkError: true,
    });

    cy.visit('http://localhost:5173/login');

    cy.contains('Google Sign-In script not loaded. Please refresh again.', {
      timeout: 8000,
    }).should('exist');
  });

});
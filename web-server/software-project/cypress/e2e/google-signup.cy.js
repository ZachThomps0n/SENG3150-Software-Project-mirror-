describe('Google Signup (frontend flow)', () => {

  // Cypress (frontend, positive): clicking the stubbed Google button
  // invokes the REAL handleGoogleCredentialResponse in SignupView.vue,
  // exercising the actual success path - axios POST, localStorage writes
  // (dashboard_notice + studybuddy_user), store update, and redirect
  // to /dashboard.
  it('signs up successfully and redirects to dashboard', () => {
    cy.buildFakeToken().then((fakeToken) => {
      cy.intercept('POST', 'http://localhost:8080/api/auth/google', {
        statusCode: 200,
        body: { userId: 1, message: 'Account created', token: fakeToken }
      }).as('googleSignupRequest');

      cy.intercept('GET', 'http://localhost:8080/api/allUserFiles*', {
        statusCode: 200,
        body: { usersContent: [] }
      });

      cy.visitWithGoogleStub('http://localhost:5173/signup');

      cy.get('#googleBtn').should('exist');
      cy.get('#fake-google-btn').click();

      cy.wait('@googleSignupRequest');
      cy.url().should('include', '/dashboard');
    });
  });

  // Cypress (frontend, negative): SignupView has only one catch branch
  // (no 401-specific handling, unlike LoginView), so any failure status
  // should show the same generic "unable to sign in" message.
  it('shows an error when Google signup fails', () => {
    cy.intercept('POST', 'http://localhost:8080/api/auth/google', {
      statusCode: 500,
    }).as('googleSignupFailed');

    cy.visitWithGoogleStub('http://localhost:5173/signup');
    cy.get('#fake-google-btn').click();

    cy.wait('@googleSignupFailed');
    cy.contains('Unable to sign in with Google right now.').should('exist');
  });

});
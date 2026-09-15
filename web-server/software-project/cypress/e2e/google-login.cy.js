// google-login.cy.js
// Performance testing for the Google login authentication endpoint.
// NOTE: Real Google OAuth cannot be automated in Cypress, since Google actively blocks automated login attempts (bot detection, CAPTCHAs,
// cross-origin restrictions). 
// Instead, these tests send requests directly to the backend endpoint using cy.request(), bypassing the UI and the
// real OAuth flow entirely. This validates backend responsiveness and basic error handling, NOT a successful end-to-end login.

describe('Google Login Performance', () => {

  // Test 1: Sends a fake/invalid credential to simulate an unauthorised login attempt. We expect the backend to reject this, but it should
  // still respond quickly.

  it('Google login endpoint responds quickly with an invalid credential', () => {
    const start = Date.now();

    cy.request({
      method: 'POST',
      url: 'http://localhost:8080/api/auth/google',
      body: { credential: 'fake-test-token' },
      // failOnStatusCode: false stops Cypress from failing the test
      // just because the server returns a non-2xx status (expected here,
      // since the credential is fake).
      failOnStatusCode: false
    }).then((response) => {
      const responseTime = Date.now() - start;

      cy.log(`API Time: ${responseTime} ms`);
      cy.log(`Status: ${response.status}`);

      // We only assert on response time here, not on the status code,
      // since we're measuring performance, not correctness of the auth logic.
      expect(responseTime).to.be.lessThan(1000);
    });
  });

  // Test 2: Sends a request with no credential field at all, to see how
  // the backend handles a malformed/missing request body, and whether
  // this affects response time compared to an invalid-but-present token.
  it('Google login endpoint handles a missing credential gracefully', () => {
    const start = Date.now();

    cy.request({
      method: 'POST',
      url: 'http://localhost:8080/api/auth/google',
      body: {}, // no credential field at all
      failOnStatusCode: false
    }).then((response) => {
      const responseTime = Date.now() - start;

      cy.log(`API Time: ${responseTime} ms`);
      cy.log(`Status: ${response.status}`);

      expect(responseTime).to.be.lessThan(1000);
    });
  });
// Test 3 (Positive Scenario): Simulates an already-authenticated user visiting the login page. Since Google's Sign-In button renders inside a cross-origin iframe (accounts.google.com), Cypress cannot click it
// directly. Instead, this test constructs a fake JWT-shaped token with a future expiry date, sets it in localStorage before the app loads, and verifies the router correctly redirects an authenticated user
// away from /login to /dashboard.
it('redirects an authenticated user to the dashboard', () => {
  const header = btoa(JSON.stringify({ alg: 'none', typ: 'JWT' }));
  const payload = btoa(JSON.stringify({
    exp: Math.floor(Date.now() / 1000) + 3600
  }));
  const fakeToken = `${header}.${payload}.fakesignature`;

  // Stub the dashboard's data-fetching calls so the fake token
  // isn't rejected by the real backend mid-flow
  cy.intercept('GET', 'http://localhost:8080/api/dashconfig*', {
    statusCode: 200,
    body: { courseList: [] }
  });
  cy.intercept('GET', 'http://localhost:8080/api/allUserFiles*', {
    statusCode: 200,
    body: { usersContent: [] }
  });

  cy.visit('http://localhost:5173/login', {
    onBeforeLoad(win) {
      win.localStorage.setItem('token', fakeToken);
      win.localStorage.setItem('studybuddy_user', JSON.stringify({ userId: 1 }));
    }
  });

  cy.url().should('include', '/dashboard');
});

});
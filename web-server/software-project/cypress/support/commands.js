// ***********************************************
// This example commands.js shows you how to
// create various custom commands and overwrite
// existing commands.
//
// For more comprehensive examples of custom
// commands please read more here:
// https://on.cypress.io/custom-commands
// ***********************************************
//
//
// -- This is a parent command --
// Cypress.Commands.add('login', (email, password) => { ... })
//
//
// -- This is a child command --
// Cypress.Commands.add('drag', { prevSubject: 'element'}, (subject, options) => { ... })
//
//
// -- This is a dual command --
// Cypress.Commands.add('dismiss', { prevSubject: 'optional'}, (subject, options) => { ... })
//
//
// -- This will overwrite an existing command --
// Cypress.Commands.overwrite('visit', (originalFn, url, options) => { ... })
// Stubs window.google's Identity Services SDK so LoginView/SignupView's
// real handleGoogleCredentialResponse can be triggered without needing
// the actual Google script, popup, or a frontend testing plugin. Must be
// called inside onBeforeLoad, BEFORE the app's own script runs, since
// both views check for window.google on mount.
function stubGoogleIdentityServices(win) {
  let capturedCallback = null;

  win.google = {
    accounts: {
      id: {
        // Captures the real callback the app registers (handleGoogleCredentialResponse)
        // so the test can invoke it later with a fake credential.
        initialize: ({ callback }) => {
          capturedCallback = callback;
        },
        // Replaces Google's real button with a plain clickable stand-in,
        // wired to invoke the captured real app callback on click.
        renderButton: (target) => {
          target.innerHTML =
            '<button id="fake-google-btn">Sign in with Google (test)</button>';
          target
            .querySelector("#fake-google-btn")
            .addEventListener("click", () => {
              capturedCallback({ credential: "fake-google-credential-token" });
            });
        },
      },
    },
  };
}

// Builds a fake, but properly JWT-shaped, token so the router's
// isTokenExpired() check (which decodes the payload and reads exp)
// accepts it as valid. Not a real signed token - only good enough
// to satisfy the frontend's own client-side check.
function buildFakeToken() {
  const header = btoa(JSON.stringify({ alg: "none", typ: "JWT" }));
  const payload = btoa(
    JSON.stringify({
      exp: Math.floor(Date.now() / 1000) + 3600,
    }),
  );
  return `${header}.${payload}.fakesignature`;
}

Cypress.Commands.add("visitWithGoogleStub", (url) => {
  // Block the real Google Identity Services script. It's loaded async in
  // index.html and, if it wins the race against onBeforeLoad, overwrites
  // window.google with the real implementation - replacing our fake
  // button with the real one and making the test flaky depending on
  // network/cache timing.
  cy.intercept("GET", "https://accounts.google.com/gsi/client*", {
    statusCode: 200,
    body: "",
  });

  cy.visit(url, {
    onBeforeLoad(win) {
      stubGoogleIdentityServices(win);
    },
  });
});

Cypress.Commands.add("buildFakeToken", () => {
  return buildFakeToken();
});

// Resuable helper for visting with auth for all cypress tests
Cypress.Commands.add("visitWithAuth", (url, userId = 1) => {
  const fakeToken = buildFakeToken();

  cy.visit(url, {
    onBeforeLoad(win) {
      win.localStorage.setItem("token", fakeToken);
      win.localStorage.setItem("studybuddy_user", JSON.stringify({ userId }));
    },
  });
});

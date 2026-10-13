describe('Edit AI Generation Request', () => {

  function visitWithAuth() {
    cy.intercept('GET', 'http://localhost:8080/api/dashconfig*', {
      statusCode: 200,
      body: { courseList: [{ course_id: 1, course_code: 'SENG3150' }] }
    });
    cy.intercept('GET', 'http://localhost:8080/api/allUserFiles*', {
      statusCode: 200,
      body: { usersContent: [] }
    });

    cy.visit('http://localhost:5173/sessions/new', {
      onBeforeLoad(win) {
        const header = btoa(JSON.stringify({ alg: 'none', typ: 'JWT' }));
        const payload = btoa(JSON.stringify({ exp: Math.floor(Date.now() / 1000) + 3600 }));
        win.localStorage.setItem('token', `${header}.${payload}.fakesignature`);
        win.localStorage.setItem('studybuddy_user', JSON.stringify({ userId: 1 }));
      }
    });
  }

  // Cypress (positive): filling the New Session form and clicking
  // "Use AI Suggestions" triggers StudySessionGeneration's auto-generate
  // on mount, producing and displaying a suggested plan.
  it('generates a session suggestion with valid inputs', () => {
    visitWithAuth();

    cy.intercept('POST', 'http://localhost:8080/api/generate-session-suggestion', {
      statusCode: 200,
      body: {
        sessionItems: [
          { activity: 'Read/skim notes', duration: 20, notes: 'Chapter 1', key: null, fileName: null }
        ]
      }
    }).as('generateRequest');

    cy.get('input[type=number]').clear().type('60');
    cy.get('select:not([data-cy])').select('High');
    cy.get('[data-cy=course-select]').select('SENG3150');
    // goal already defaults to "Exam prep" - leave as-is for the positive case

    cy.get('[data-cy=use-ai-suggestions]').click();
    cy.wait('@generateRequest');

    cy.contains('Suggested plan').should('exist');
    cy.contains('Read/skim notes').should('exist');
  });

  // Cypress (negative): clearing the goal field (which defaults to
  // "Exam prep", not blank) and submitting is rejected by the backend
  // (400). The real catch block in StudySessionGeneration.vue sets
  // errorMessage.value = "Failed to generate study session", which
  // confirms the finally block still runs (loading cleared) even on
  // failure.
  it('shows an error when the goal field is cleared', () => {
    visitWithAuth();

    cy.intercept('POST', 'http://localhost:8080/api/generate-session-suggestion', {
      statusCode: 400,
    }).as('generateRequestInvalid');

    cy.get('input[type=number]').clear().type('60');
    cy.get('select:not([data-cy])').select('High');
    cy.get('[data-cy=course-select]').select('SENG3150');
    cy.get('input[type=text]').clear();

    cy.get('[data-cy=use-ai-suggestions]').click();
    cy.wait('@generateRequestInvalid');

    cy.contains('Failed to generate study session').should('exist');
    cy.contains('This may take some').should('not.exist');
  });

});
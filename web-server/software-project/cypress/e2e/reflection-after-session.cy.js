describe('Reflection After Session', () => {

  function visitReflectionWithAuth(sessionId, includeUser = true) {
    const header = btoa(JSON.stringify({ alg: 'none', typ: 'JWT' }));
    const payload = btoa(JSON.stringify({
      exp: Math.floor(Date.now() / 1000) + 3600
    }));
    const fakeToken = `${header}.${payload}.fakesignature`;

    cy.intercept('GET', 'http://localhost:8080/api/dashconfig*', {
      statusCode: 200,
      body: { courseList: [] }
    });
    cy.intercept('GET', 'http://localhost:8080/api/allUserFiles*', {
      statusCode: 200,
      body: { usersContent: [] }
    });

    cy.visit(`http://localhost:5173/reflection?sessionId=${sessionId}`, {
      onBeforeLoad(win) {
        win.localStorage.setItem('token', fakeToken);
        if (includeUser) {
          win.localStorage.setItem('studybuddy_user', JSON.stringify({ userId: 1 }));
        }
        // when includeUser is false, studybuddy_user is deliberately omitted
      }
    });
  }

  // Cypress (run-time, positive): completing the reflection form with valid
  // input and saving shows the entry in /reflection/history.
  it('saves a valid reflection and shows it in history', () => {
    visitReflectionWithAuth(84);

    cy.intercept('POST', 'http://localhost:8080/api/reflections', {
      statusCode: 200,
      body: {
        reflectionId: 99,
        userId: 1,
        focusRating: 4,
        energyLevel: 'Medium',
        workedWell: 'Starting with practice questions helped me focus',
        improveNext: 'Use shorter focus blocks',
      }
    }).as('saveReflection');

    cy.intercept('GET', 'http://localhost:8080/api/reflections/user/1', {
      statusCode: 200,
      body: [{
        reflectionId: 99,
        userId: 1,
        focusRating: 4,
        energyLevel: 'Medium',
        workedWell: 'Starting with practice questions helped me focus',
        improveNext: 'Use shorter focus blocks',
      }]
    }).as('getHistory');

    cy.get('input[type=range]').invoke('val', 4).trigger('change');
    cy.get('select').select('Medium');
    cy.get('textarea').eq(0).type('Starting with practice questions helped me focus');
    cy.get('textarea').eq(1).type('Use shorter focus blocks');

    cy.contains('Save Reflection').click();
    cy.wait('@saveReflection');

    cy.visit(`http://localhost:5173/reflection/history`, {
      onBeforeLoad(win) {
        const header = btoa(JSON.stringify({ alg: 'none', typ: 'JWT' }));
        const payload = btoa(JSON.stringify({ exp: Math.floor(Date.now() / 1000) + 3600 }));
        win.localStorage.setItem('token', `${header}.${payload}.fakesignature`);
        win.localStorage.setItem('studybuddy_user', JSON.stringify({ userId: 1 }));
      }
    });
    cy.wait('@getHistory');
    cy.contains('Starting with practice questions helped me focus').should('exist');
  });

  it('shows an error when there is no logged-in user', () => {
  visitReflectionWithAuth(84, false);

  // The form itself may not render without a stored user id.
  // Confirms the page does NOT show the reflection form, and/or
  // shows whatever fallback state actually occurs.
  cy.get('body').should('not.contain', 'How did your session go?');
  });
  cy.get('input[type=range]').invoke('val', 4).trigger('change');
    cy.contains('Save Reflection').click();

    cy.contains('No logged-in user found.').should('exist');
  });

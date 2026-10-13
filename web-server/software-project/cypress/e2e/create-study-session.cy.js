describe("Create Study Session", () => {
  const token = Cypress.env("TEST_TOKEN");
  const userId = Number(Cypress.env("TEST_USER_ID"));

  function openNewSessionPage() {
    cy.visit("/sessions/new", {
      onBeforeLoad(win) {
        win.localStorage.setItem("token", token);
        win.localStorage.setItem(
          "studybuddy_user",
          JSON.stringify({ userId }),
        );
      },
    });
  }

  function selectFirstCourse() {
    cy.get('[data-testid="session-course"] option')
      .should("have.length.greaterThan", 0)
      .first()
      .invoke("text")
      .then((course) => {
        cy.get('[data-testid="session-course"]')
          .select(course.trim());
      });
  }

  beforeEach(() => {
    cy.intercept(
      "GET",
      "**/api/dashconfig*",
    ).as("loadCourses");

    cy.intercept(
      "POST",
      "**/api/study-sessions",
    ).as("createSession");

    cy.intercept(
      "GET",
      "**/api/study-sessions/*?userId=*",
    ).as("loadSession");

    cy.intercept(
      "GET",
      "**/api/session-activities?sessionId=*",
    ).as("loadActivities");

    openNewSessionPage();

    cy.wait("@loadCourses")
      .its("response.statusCode")
      .should("eq", 200);
  });

  it("creates a session with one activity and saves successfully", () => {
    cy.intercept(
      "POST",
      "**/api/session-activities",
    ).as("createActivity");

    cy.intercept(
      "PUT",
      "**/api/study-sessions/*",
    ).as("saveSession");

    selectFirstCourse();

    cy.get('[data-testid="create-manual-session"]')
      .click();

    cy.wait("@createSession")
      .then((interception) => {
        expect(interception.response?.statusCode)
          .to.eq(200);

        const sessionId =
          interception.response?.body.sessionId;

        expect(sessionId).to.be.a("number");

        cy.url().should(
          "include",
          `/sessions/${sessionId}/edit`,
        );
      });

    cy.wait("@loadSession")
      .its("response.statusCode")
      .should("eq", 200);

    cy.wait("@loadActivities")
      .its("response.statusCode")
      .should("eq", 200);

    cy.get('[data-testid="session-title"]')
      .clear()
      .type("Algorithms Study");

    cy.get('[data-testid="activity-name"]')
      .type("Review algorithms");

    cy.get('[data-testid="activity-minutes"]')
      .clear()
      .type("30");

    cy.get('[data-testid="add-activity"]')
      .click();

    cy.wait("@createActivity")
      .then((interception) => {
        expect(interception.response?.statusCode)
          .to.eq(200);

        expect(
          interception.request.body.durationMinutes,
        ).to.eq(30);
      });

    cy.get('[data-testid="activity-item"]')
      .should("have.length", 1)
      .and("contain.text", "Review algorithms");

    // addActivity() automatically updates total session time.
    cy.wait("@saveSession")
      .its("response.statusCode")
      .should("eq", 200);

    cy.get('[data-testid="save-session"]')
      .click();

    cy.wait("@saveSession")
      .then((interception) => {
        expect(interception.response?.statusCode)
          .to.eq(200);

        expect(interception.request.body.title)
          .to.eq("Algorithms Study");

        expect(interception.request.body.totalMinutes)
          .to.eq(30);
      });

    cy.contains("Session saved.")
      .should("be.visible");
  });

  it("shows an inline validation error when saving with zero activities", () => {
    let saveRequests = 0;

    cy.intercept(
      "PUT",
      "**/api/study-sessions/*",
      (request) => {
        saveRequests += 1;
        request.continue();
      },
    );

    selectFirstCourse();

    cy.get('[data-testid="create-manual-session"]')
      .click();

    cy.wait("@createSession").then((interception) => {
        expect(interception.response?.statusCode).to.eq(200);

        const sessionId = interception.response?.body.sessionId;

        expect(sessionId).to.be.a("number");

        cy.url().should("include", `/sessions/${sessionId}/edit`,);
      });

    cy.wait("@loadSession").its("response.statusCode").should("eq", 200);

    cy.wait("@loadActivities").its("response.statusCode").should("eq", 200);

    cy.get('[data-testid="activity-item"]').should("not.exist");

    cy.get('[data-testid="save-session"]').click();

    cy.get('[data-testid="activity-validation-error"]').should("be.visible").and("contain.text",
        "Please add at least one activity before saving.");

    cy.url().should("match",/\/sessions\/\d+\/edit/);

    cy.then(() => {
      expect(saveRequests).to.eq(0);
    });
  });
});
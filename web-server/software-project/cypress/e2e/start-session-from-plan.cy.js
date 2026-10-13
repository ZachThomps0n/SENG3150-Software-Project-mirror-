describe("Start Session From Saved Plan", () => {
  const token = Cypress.env("TEST_TOKEN");
  const userId = Number(Cypress.env("TEST_USER_ID"));

  const plan = {
    planId: 10,
    userId,
    title: "Algorithms Revision",
    goal: "Prepare for exam",
    note: "Focus on algorithms",
    totalMinutes: 60,
    createdAt: "2026-10-13T10:00:00",
    sessionsCompleted: 0,
  };

  const planActivities = [
    {
      planActivityId: 101,
      planId: 10,
      activityName: "Review lecture notes",
      durationMinutes: 30,
      activityOrder: 0,
      note: "Week 4",
    },
    {
      planActivityId: 102,
      planId: 10,
      activityName: "Practice questions",
      durationMinutes: 30,
      activityOrder: 1,
      note: "Tutorial set",
    },
  ];

  function setLoginState(win) {
    win.localStorage.setItem("token", token);

    win.localStorage.setItem(
      "studybuddy_user",
      JSON.stringify({
        userId,
      })
    );
  }

  beforeEach(() => {
    // Load a known saved plan for each test.
    cy.intercept(
      "GET",
      "**/api/plans/10?userId=*",
      {
        statusCode: 200,
        body: plan,
      }
    ).as("loadPlan");

    cy.intercept(
      "GET",
      "**/api/plan-activities?planId=10",
      {
        statusCode: 200,
        body: planActivities,
      }
    ).as("loadPlanActivities");
  });

  it("opens Edit Session pre-filled with activities from the saved plan", () => {
    // Tests the successful user journey from saved plan to editable session.
    cy.intercept(
      "POST",
      "**/api/plans/10/start-session?userId=*",
      {
        statusCode: 200,
        body: {
          sessionId: 50,
          planId: 10,
          userId,
          title: "Algorithms Revision",
          status: "ACTIVE",
          startedAt: "2026-10-13T11:00:00",
          completedAt: null,
          totalMinutes: 60,
        },
      }
    ).as("startSession");

    // Data loaded by the Edit Session page.
    cy.intercept(
      "GET",
      "**/api/study-sessions/50?userId=*",
      {
        statusCode: 200,
        body: {
          sessionId: 50,
          planId: 10,
          userId,
          title: "Algorithms Revision",
          status: "ACTIVE",
          startedAt: "2026-10-13T11:00:00",
          completedAt: null,
          totalMinutes: 60,
        },
      }
    ).as("loadSession");

    cy.intercept(
      "GET",
      "**/api/session-activities?sessionId=50",
      {
        statusCode: 200,
        body: [
          {
            sessionActivityId: 201,
            sessionId: 50,
            activityName: "Review lecture notes",
            durationMinutes: 30,
            activityOrder: 0,
            note: "Week 4",
            isCompleted: false,
          },
          {
            sessionActivityId: 202,
            sessionId: 50,
            activityName: "Practice questions",
            durationMinutes: 30,
            activityOrder: 1,
            note: "Tutorial set",
            isCompleted: false,
          },
        ],
      }
    ).as("loadSessionActivities");

    cy.visit("/plans/10", {
      onBeforeLoad: setLoginState,
    });

    cy.wait("@loadPlan");

    cy.get('[data-testid="start-plan-session"]')
      .should("be.visible")
      .click();

    cy.wait("@startSession")
      .its("response.statusCode")
      .should("eq", 200);

    cy.url().should("include", "/sessions/50/edit");

    cy.wait("@loadSession");
    cy.wait("@loadSessionActivities");

    // Session title should be pre-filled from the plan.
    cy.get('[data-testid="session-title"]')
      .should("have.value", "Algorithms Revision");

    // Both plan activities should appear in the new session.
    cy.get('[data-testid="activity-item"]')
      .should("have.length", 2);

    cy.get('[data-testid="activity-item"]')
      .eq(0)
      .find('[data-testid="activity-name"]')
      .should("have.value", "Review lecture notes");

    cy.get('[data-testid="activity-item"]')
      .eq(1)
      .find('[data-testid="activity-name"]')
      .should("have.value", "Practice questions");
  });

  it("shows an error when the saved plan has been deleted", () => {
    // Tests graceful handling when a plan disappears before the session starts.
    cy.intercept(
      "POST",
      "**/api/plans/10/start-session?userId=*",
      {
        statusCode: 404,
        body: "Plan not found",
      }
    ).as("startDeletedPlan");

    cy.visit("/plans/10", {
      onBeforeLoad: setLoginState,
    });

    cy.wait("@loadPlan");

    cy.get('[data-testid="start-plan-session"]')
      .should("be.visible")
      .click();

    cy.wait("@startDeletedPlan")
      .its("response.statusCode")
      .should("eq", 404);

    cy.get('[data-testid="plan-error"]')
      .should("be.visible")
      .and("contain.text", "Plan not found");

    // User should remain on the plan page after the error.
    cy.url().should("include", "/plans/10");
  });
});
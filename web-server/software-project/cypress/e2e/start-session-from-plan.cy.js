describe("Start Session From Saved Plan", () => {
  const userId = 1;

  const byCy = (id) => cy.get(`[data-cy="${id}"]`);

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

  const session = {
    sessionId: 50,
    planId: 10,
    userId,
    title: "Algorithms Revision",
    status: "ACTIVE",
    startedAt: "2026-10-13T11:00:00",
    completedAt: null,
    totalMinutes: 60,
  };

  beforeEach(() => {
    // Stop the fake token reaching the real backend (403 redirects to /login).
    cy.intercept("GET", "**/api/dashconfig*", {
      statusCode: 200,
      body: {
        courseList: [
          {
            course_id: 2,
            course_code: "SENG3150",
            semester: 1,
            year: "2026-12-12",
          },
        ],
      },
    });

    cy.intercept("GET", "**/api/allUserFiles*", {
      statusCode: 200,
      body: { usersContent: [] },
    });

    // Load a known saved plan for each test.
    cy.intercept("GET", "**/api/plans/10?userId=*", {
      statusCode: 200,
      body: plan,
    }).as("loadPlan");

    cy.intercept("GET", "**/api/plan-activities?planId=10", {
      statusCode: 200,
      body: planActivities,
    }).as("loadPlanActivities");
  });

  it("opens Edit Session pre-filled with activities from the saved plan", () => {
    // Tests the successful user journey from saved plan to editable session.
    cy.intercept("POST", "**/api/plans/10/start-session?userId=*", {
      statusCode: 200,
      body: session,
    }).as("startSession");

    // Data loaded by the Edit Session page.
    cy.intercept("GET", "**/api/study-sessions/50?userId=*", {
      statusCode: 200,
      body: session,
    }).as("loadSession");

    cy.intercept("GET", "**/api/session-activities?sessionId=50", {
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
    }).as("loadSessionActivities");

    cy.visitWithAuth("/plans/10", userId);

    cy.wait("@loadPlan");

    byCy("start-plan-session").should("be.visible").click();

    cy.wait("@startSession").its("response.statusCode").should("eq", 200);

    cy.url().should("include", "/sessions/50/edit");

    cy.wait("@loadSession");
    cy.wait("@loadSessionActivities");

    // Session title should be pre-filled from the plan (a real <input>).
    byCy("session-title").should("have.value", "Algorithms Revision");

    // Both plan activities should appear in the new session.
    byCy("activity-item").should("have.length", 2);

    // Row names are text in a <div> ("1. Review lecture notes"), not inputs.
    byCy("activity-item")
      .eq(0)
      .find('[data-cy="activity-name"]')
      .should("contain.text", "Review lecture notes");

    byCy("activity-item")
      .eq(1)
      .find('[data-cy="activity-name"]')
      .should("contain.text", "Practice questions");
  });

  it("shows an error when the saved plan has been deleted", () => {
    // Tests graceful handling when a plan disappears before the session starts.
    cy.intercept("POST", "**/api/plans/10/start-session?userId=*", {
      statusCode: 404,
      body: "Plan not found",
    }).as("startDeletedPlan");

    cy.visitWithAuth("/plans/10", userId);

    cy.wait("@loadPlan");

    byCy("start-plan-session").should("be.visible").click();

    cy.wait("@startDeletedPlan").its("response.statusCode").should("eq", 404);

    byCy("plan-error").should("be.visible").and("contain.text", "404");

    // User should remain on the plan page after the error.
    cy.url().should("include", "/plans/10");
  });
});

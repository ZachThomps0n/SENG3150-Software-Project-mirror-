describe("Ai Generation of Study Plan", () => {
  it("shows the suggested plan when AI generation succeeds", () => {
    const sessionId = 1;
    let activities = [];

    const session = {
      sessionId,
      planId: null,
      userId: 1,
      title: "New Session",
      status: "ACTIVE",
      startedAt: "2026-10-18T08:37:46.656648",
      completedAt: null,
      totalMinutes: 60,
    };

    const byCy = (id) => cy.get(`[data-cy="${id}"]`);

    cy.intercept(
      "POST",
      "http://localhost:8080/api/generate-session-suggestion",
      {
        statusCode: 200,
        body: {
          sessionItems: [
            {
              activity: "Practice questions",
              duration: 30,
              key: "SENG3150/week3.pdf",
              fileName: "week3.pdf",
            },
            {
              activity: "Review mistakes",
              duration: 20,
              key: null,
              fileName: null,
            },
          ],
        },
      },
    ).as("generateSession");

    cy.intercept("GET", "http://localhost:8080/api/dashconfig*", {
      statusCode: 200,
      body: {
        courseList: [
          {
            course_id: 1,
            course_code: "SENG3150",
          },
        ],
      },
    }).as("dashConfig");

    cy.intercept("GET", "http://localhost:8080/api/allUserFiles*", {
      statusCode: 200,
      body: {
        usersContent: [],
      },
    }).as("userFiles");

    cy.intercept("POST", "**/api/study-sessions", {
      statusCode: 200,
      body: session,
    }).as("createSession");

    cy.intercept("POST", "**/api/session-activities", (req) => {
      const created = {
        sessionActivityId: 1 + activities.length,
        isCompleted: false,
        ...req.body,
      };
      activities.push(created);
      req.reply({ statusCode: 200, body: created });
    }).as("createActivity");

    cy.intercept("GET", `**/api/study-sessions/${sessionId}?userId=*`, {
      statusCode: 200,
      body: session,
    }).as("loadSession");

    cy.intercept(
      "GET",
      `**/api/session-activities?sessionId=${sessionId}`,
      (req) => {
        req.reply({ statusCode: 200, body: activities });
      },
    ).as("loadActivities");

    cy.intercept("PUT", `**/api/study-sessions/${sessionId}`, (req) => {
      req.reply({ statusCode: 200, body: { ...session, ...req.body } });
    }).as("saveSession");

    cy.intercept("POST", `**/api/study-sessions/${sessionId}/save-as-plan*`, {
      statusCode: 200,
      body: {
        planId: 20,
        userId: 1,
        title: "New Session",
        totalMinutes: 50,
      },
    }).as("saveAsPlan");

    cy.visitWithAuth("http://localhost:5173/sessions/new");

    cy.wait("@dashConfig");
    cy.wait("@userFiles");

    cy.get('[data-cy="course-select"]').select("SENG3150");
    cy.get('[data-cy="use-ai-suggestions"]').click();

    cy.wait("@generateSession");

    cy.contains("Suggested plan").should("be.visible");
    cy.contains("Practice questions").should("be.visible");
    cy.contains("30m").should("be.visible");
    cy.contains("Review mistakes").should("be.visible");
    cy.contains("20m").should("be.visible");

    // Section to save plan with name
    cy.get('[data-cy="edit-draft-plans"]').click();
    cy.wait("@createSession").its("response.statusCode").should("eq", 200);

    cy.wait("@loadSession");
    cy.wait("@loadActivities");

    byCy("session-title").clear().type("Review Questions");

    cy.get('[data-cy="save-as-plan-toggle"]').click();
    cy.contains(".toggle-label", "Yes").should("exist");
    cy.get('[data-cy="save-session"]').click();

    cy.wait("@saveSession").its("response.statusCode").should("eq", 200);
    cy.wait("@saveAsPlan").its("response.statusCode").should("eq", 200);

    cy.contains("Session saved.").should("be.visible");
  });

  it("shows an error when AI generation fails", () => {
    cy.intercept(
      "POST",
      "http://localhost:8080/api/generate-session-suggestion",
      {
        statusCode: 500,
      },
    ).as("generateSession");

    cy.intercept("GET", "http://localhost:8080/api/dashconfig*", {
      statusCode: 200,
      body: {
        courseList: [
          {
            course_id: 1,
            course_code: "SENG3150",
          },
        ],
      },
    }).as("dashConfig");

    cy.intercept("GET", "http://localhost:8080/api/allUserFiles*", {
      statusCode: 200,
      body: {
        usersContent: [],
      },
    }).as("userFiles");

    cy.visitWithAuth("http://localhost:5173/sessions/new");

    cy.wait("@dashConfig");
    cy.wait("@userFiles");

    cy.get('[data-cy="course-select"]').select("SENG3150");
    cy.get('[data-cy="use-ai-suggestions"]').click();

    cy.wait("@generateSession");

    cy.contains("Failed to generate study session").should("be.visible");
  });
});

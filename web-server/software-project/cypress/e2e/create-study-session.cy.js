describe("Create Study Session", () => {
  const userId = 1;
  const sessionId = 50;

  let activities;

  const buildSession = (overrides = {}) => ({
    sessionId,
    planId: null,
    userId,
    title: "New Session",
    status: "ACTIVE",
    startedAt: "2026-10-16T10:00:00",
    completedAt: null,
    totalMinutes: 0,
    ...overrides,
  });

  const byCy = (id) => cy.get(`[data-cy="${id}"]`);

  function selectFirstCourse() {
    byCy("course-select").select("SENG3150");
  }

  function createSessionAndWaitForEditPage() {
    selectFirstCourse();

    byCy("create-manual-session").click();

    cy.wait("@createSession").then((interception) => {
      expect(interception.response?.statusCode).to.eq(200);

      const id = interception.response?.body.sessionId;

      expect(id).to.be.a("number");

      cy.url().should("include", `/sessions/${id}/edit`);
    });

    cy.wait("@loadSession").its("response.statusCode").should("eq", 200);

    cy.wait("@loadActivities").its("response.statusCode").should("eq", 200);
  }

  beforeEach(() => {
    activities = [];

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
          {
            course_id: 3,
            course_code: "SENG3320",
            semester: 1,
            year: "2026-12-12",
          },
        ],
      },
    }).as("loadCourses");

    cy.intercept("GET", "**/api/allUserFiles*", {
      statusCode: 200,
      body: { usersContent: [] },
    });

    cy.intercept("POST", "**/api/study-sessions", {
      statusCode: 200,
      body: buildSession(),
    }).as("createSession");

    cy.intercept("GET", "**/api/study-sessions/*?userId=*", {
      statusCode: 200,
      body: buildSession(),
    }).as("loadSession");

    cy.intercept("GET", "**/api/session-activities?sessionId=*", (req) => {
      req.reply({ statusCode: 200, body: activities });
    }).as("loadActivities");

    cy.visitWithAuth("/sessions/new", userId);

    cy.wait("@loadCourses").its("response.statusCode").should("eq", 200);
  });

  it("creates a session with one activity and saves successfully", () => {
    cy.intercept("POST", "**/api/session-activities", (req) => {
      const created = {
        sessionActivityId: 201,
        isCompleted: false,
        ...req.body,
      };
      activities.push(created);
      req.reply({ statusCode: 200, body: created });
    }).as("createActivity");

    cy.intercept("PUT", "**/api/study-sessions/*", (req) => {
      req.reply({ statusCode: 200, body: { ...buildSession(), ...req.body } });
    }).as("saveSession");

    createSessionAndWaitForEditPage();

    byCy("session-title").clear().type("Algorithms Study");

    byCy("new-activity-name").type("Review algorithms");

    byCy("new-activity-minutes").clear().type("30");

    byCy("add-activity").click();

    cy.wait("@createActivity").then((interception) => {
      expect(interception.response?.statusCode).to.eq(200);
      expect(interception.request.body.durationMinutes).to.eq(30);
    });

    byCy("activity-item")
      .should("have.length", 1)
      .and("contain.text", "Review algorithms");

    // addActivity() automatically updates total session time.
    cy.wait("@saveSession").its("response.statusCode").should("eq", 200);

    byCy("save-session").click();

    cy.wait("@saveSession").then((interception) => {
      expect(interception.response?.statusCode).to.eq(200);
      expect(interception.request.body.title).to.eq("Algorithms Study");
      expect(interception.request.body.totalMinutes).to.eq(30);
    });

    cy.contains("Session saved.").should("be.visible");
  });

  it("shows an inline validation error when saving with zero activities", () => {
    let saveRequests = 0;

    cy.intercept("PUT", "**/api/study-sessions/*", (req) => {
      saveRequests += 1;
      req.reply({ statusCode: 200, body: { ...buildSession(), ...req.body } });
    });

    createSessionAndWaitForEditPage();

    byCy("activity-item").should("not.exist");

    byCy("save-session").click();

    cy.contains("Please add at least one activity before saving.").should(
      "be.visible",
    );

    cy.url().should("match", /\/sessions\/\d+\/edit/);

    cy.then(() => {
      expect(saveRequests).to.eq(0);
    });
  });
});

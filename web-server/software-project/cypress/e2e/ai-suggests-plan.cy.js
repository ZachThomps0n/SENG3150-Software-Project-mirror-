describe("Ai Generation of Study Plan", () => {
  it("shows the suggested plan when AI generation succeeds", () => {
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

# SENG3150-Software-Project

# Vueapp:

First load, open a terminal inside the project, SENG3150-Software-Project/vueapp. Then run the following commands:
`npm install`
This will install all the packages need for the project, but you might need to install npm from their website: https://www.npmjs.com/ This is a library package manager.

Once they are install you can run
`npm run dev`
This will run the front end in development mode, it will provide a localhost link for you to click.

# Spring Boot:

Navigate to web-server/software-project and run, make sure your have a .env inside this folder.
`mvn spring-boot:run`

## Debug Tips:

- If for token issues make sure you have some `JWT_SECRET` within the .env

# Canvas Container / Docker:

Navigate to WLS, ~/canvas-lms
Run
`docker compose up -d`
To start running canvas docker container

Other Notes: If port number needs changing;
`vim docker-compose.override.yml`

You will also need to have `CANVAS_ACCESS_TOKEN` in some .env to be accessed when you make your own canvas docer container

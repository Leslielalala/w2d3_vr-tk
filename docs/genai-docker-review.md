# GenAI Docker Review (Task 6)

- Suggestion taken: run `fx-app-spring` as a non-root user in its runtime image. This improves container isolation without changing app behavior because it already listens on port 8080.
- Suggestion rejected: switch Java runtime base to Alpine. That can reduce image size, but it may change JVM/runtime behavior (musl vs glibc), so the risk is not worth it in this exercise.
- Startup-race answer check: the reliable fix is database healthcheck plus `depends_on: condition: service_healthy` (ready vs started). Advice like `sleep`, plain `depends_on`, or `restart: always` only hides the race.

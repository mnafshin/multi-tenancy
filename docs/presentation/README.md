# Reveal.js Presentation

This folder contains a Reveal.js deck describing the architecture and tests in this repository.

## Files

- `index.html`: main presentation file

## Run locally

From the repository root:

```bash
cd docs/presentation
python3 -m http.server 8080
```

Then open:

- `http://localhost:8080/index.html`

## Alternate run (without local server)

You can open `docs/presentation/index.html` directly in a browser, but running a local server is recommended for best compatibility.

## Slide topics

- Multi-tenancy approaches and trade-offs
- Setup model for each approach
- Integration test mapping in `src/test/java/info/mnafshin/multitenancy/integration`
- How to run tests with Gradle


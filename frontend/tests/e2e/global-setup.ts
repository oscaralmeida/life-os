const apiURL = process.env.PLAYWRIGHT_API_URL ?? "http://localhost:8080/api/v1";

export default async function globalSetup() {
  const healthUrl = apiURL.replace(/\/api\/v1\/?$/, "") + "/api/v1/actuator/health";
  try {
    const response = await fetch(healthUrl);
    if (!response.ok) {
      console.warn(
        `[e2e] Backend não respondeu em ${healthUrl}. Inicie PostgreSQL + backend antes dos testes E2E.`,
      );
    }
  } catch {
    console.warn(
      `[e2e] Backend indisponível (${healthUrl}). Testes E2E exigem API em execução.`,
    );
  }
}

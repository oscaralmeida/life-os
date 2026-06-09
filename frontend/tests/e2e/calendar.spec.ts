import { expect, test } from "@playwright/test";

test.describe("Calendário (US1–US3)", () => {
  test("exibe tarefas com vencimento no mês e oculta tarefas sem prazo", async ({ page }) => {
    await page.goto("/");
    await page.getByRole("button", { name: "Calendário" }).click();
    await expect(page.getByRole("heading", { name: "Calendário" })).toBeVisible();

    await page.getByRole("button", { name: "Tarefas" }).click();
    await page.getByRole("textbox", { name: /Título/i }).first().fill("Sem prazo no calendário");
    await page.getByRole("button", { name: "Adicionar tarefa" }).click();

    await page.getByRole("textbox", { name: /Título/i }).first().fill("Com prazo junho");
    await page.getByLabel("Vencimento").fill("2026-06-20");
    await page.getByRole("button", { name: "Adicionar tarefa" }).click();

    await page.getByRole("button", { name: "Calendário" }).click();
    await expect(page.getByText("Com prazo junho")).toBeVisible();
    await expect(page.getByText("Sem prazo no calendário")).not.toBeVisible();
  });

  test("navega entre modos e períodos", async ({ page }) => {
    await page.goto("/");
    await page.getByRole("button", { name: "Calendário" }).click();

    await page.getByRole("button", { name: "Semana" }).click();
    await expect(page.getByTestId("week-calendar")).toBeVisible();

    await page.getByRole("button", { name: "Dia" }).click();
    await expect(page.getByTestId("day-calendar")).toBeVisible();

    await page.getByRole("button", { name: "Mês" }).click();
    await expect(page.getByTestId("month-calendar")).toBeVisible();

    await page.getByRole("button", { name: /próximo período/i }).click();
    await page.getByRole("button", { name: "Hoje" }).click();
  });

  test("cria tarefa pelo calendário com vencimento do dia", async ({ page }) => {
    await page.goto("/");
    await page.getByRole("button", { name: "Calendário" }).click();

    const todayCell = page.locator(".month-calendar-cell--today").first();
    await todayCell.click();

    await page.getByRole("textbox", { name: /Título/i }).fill("Criada no calendário");
    await page.getByRole("button", { name: "Adicionar tarefa" }).click();

    await expect(page.getByText("Criada no calendário")).toBeVisible();
  });
});

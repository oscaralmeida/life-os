import { expect, test } from "@playwright/test";

test.describe("Fluxo MVP de tarefas (SC-004)", () => {
  test("criar, ordenar por prioridade e concluir tarefa", async ({ page }) => {
    await page.goto("/");

    await expect(page.getByRole("heading", { name: "Tarefas pendentes" })).toBeVisible();

    await page.getByRole("textbox", { name: /Título/i }).first().fill("Tarefa prioridade baixa");
    await page.getByLabel("Prioridade").selectOption("low");
    await page.getByRole("button", { name: "Adicionar tarefa" }).click();
    await expect(page.getByText("Tarefa prioridade baixa")).toBeVisible();

    await page.getByRole("textbox", { name: /Título/i }).first().fill("Tarefa prioridade alta");
    await page.getByLabel("Prioridade").selectOption("high");
    await page.getByRole("button", { name: "Adicionar tarefa" }).click();
    await expect(page.getByText("Tarefa prioridade alta")).toBeVisible();

    const titles = page.locator(".task-item-title");
    await expect(titles.first()).toHaveText("Tarefa prioridade alta");

    await page
      .getByRole("checkbox", { name: "Concluir tarefa: Tarefa prioridade alta" })
      .click();
    await expect(page.getByText("Tarefa prioridade alta")).not.toBeVisible();
    await expect(page.getByText("Tarefa prioridade baixa")).toBeVisible();

    await page.getByRole("button", { name: "Concluídas" }).click();
    await expect(page.getByRole("heading", { name: "Tarefas concluídas" })).toBeVisible();
    await expect(page.getByText("Tarefa prioridade alta")).toBeVisible();
  });
});

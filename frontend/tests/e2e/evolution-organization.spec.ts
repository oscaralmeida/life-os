import { expect, test } from "@playwright/test";

test.describe("Evolução 1 — Organização de tarefas", () => {
  test("US1: ordena tarefas por data de vencimento", async ({ page }) => {
    await page.goto("/");
    await expect(page.getByRole("heading", { name: "Tarefas pendentes" })).toBeVisible();

    await page.getByRole("textbox", { name: /Título/i }).first().fill("Tarefa sem prazo");
    await page.getByLabel("Prioridade").selectOption("medium");
    await page.getByRole("button", { name: "Adicionar tarefa" }).click();
    await expect(page.getByText("Tarefa sem prazo")).toBeVisible();

    await page.getByRole("textbox", { name: /Título/i }).first().fill("Tarefa prazo 15");
    await page.getByLabel("Prioridade").selectOption("medium");
    await page.getByLabel("Vencimento").first().fill("2026-06-15");
    await page.getByRole("button", { name: "Adicionar tarefa" }).click();
    await expect(page.getByText("Tarefa prazo 15")).toBeVisible();

    await page.getByRole("textbox", { name: /Título/i }).first().fill("Tarefa prazo 10");
    await page.getByLabel("Prioridade").selectOption("medium");
    await page.getByLabel("Vencimento").first().fill("2026-06-10");
    await page.getByRole("button", { name: "Adicionar tarefa" }).click();
    await expect(page.getByText("Tarefa prazo 10")).toBeVisible();

    const titles = page.locator(".task-item-title");
    await expect(titles.nth(0)).toHaveText("Tarefa prazo 10");
    await expect(titles.nth(1)).toHaveText("Tarefa prazo 15");
    await expect(titles.nth(2)).toHaveText("Tarefa sem prazo");
  });

  test("US2: cria etiqueta na criação e exibe na lista após salvar", async ({ page }) => {
    const tagName = `tag-create-${Date.now()}`;
    const taskTitle = `Tarefa tag ${Date.now()}`;

    await page.goto("/");

    await page.getByRole("textbox", { name: /Título/i }).first().fill(taskTitle);
    await page.getByLabel("Nome da nova etiqueta").fill(tagName);
    await page.getByRole("button", { name: "Adicionar" }).click();
    await expect(page.getByText(tagName)).toBeVisible();

    await page.getByRole("button", { name: "Adicionar tarefa" }).click();
    await expect(page.getByText(taskTitle)).toBeVisible();
    await expect(page.getByText(tagName)).toBeVisible();
  });

  test("US3: subtarefa não aparece na lista principal e resumo é exibido", async ({ page }) => {
    const taskTitle = `Tarefa subtarefas ${Date.now()}`;

    await page.goto("/");

    await page.getByRole("textbox", { name: /Título/i }).first().fill(taskTitle);
    await page.getByRole("button", { name: "Adicionar tarefa" }).click();
    await expect(page.getByText(taskTitle)).toBeVisible();

    await page.getByRole("button", { name: `Editar tarefa: ${taskTitle}` }).click();
    await page.getByLabel("Título da subtarefa").fill("Passo 1");
    await page.getByRole("button", { name: "Adicionar" }).click();
    await expect(page.getByText("Passo 1")).toBeVisible();

    await page.getByRole("button", { name: /cancelar/i }).click();

    await expect(page.locator(".task-item-title", { hasText: "Passo 1" })).toHaveCount(0);
    await expect(page.getByText(/Subtarefas: 0\/1/i)).toBeVisible();

    await page.getByRole("button", { name: `Editar tarefa: ${taskTitle}` }).click();
    await page.getByLabel("Concluir subtarefa: Passo 1").click();
    await page.getByRole("button", { name: /cancelar/i }).click();

    await expect(page.getByText(/Subtarefas: 1\/1/i)).toBeVisible();
  });

  test("SC-004: regressão baseline sem vencimento, tag ou subtarefa", async ({ page }) => {
    await page.goto("/");

    await page.getByRole("textbox", { name: /Título/i }).first().fill("Tarefa baseline evolução");
    await page.getByLabel("Prioridade").selectOption("high");
    await page.getByRole("button", { name: "Adicionar tarefa" }).click();
    await expect(page.getByText("Tarefa baseline evolução")).toBeVisible();

    await page
      .getByRole("checkbox", { name: "Concluir tarefa: Tarefa baseline evolução" })
      .click();
    await expect(page.getByText("Tarefa baseline evolução")).not.toBeVisible();

    await page.getByRole("button", { name: "Concluídas" }).click();
    await expect(page.getByRole("heading", { name: "Tarefas concluídas" })).toBeVisible();
    await expect(page.getByText("Tarefa baseline evolução")).toBeVisible();
  });
});

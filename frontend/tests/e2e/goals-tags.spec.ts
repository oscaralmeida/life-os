import { expect, test } from "@playwright/test";

test.describe("Metas e etiquetas", () => {
  test("criar meta e vincular tarefa", async ({ page }) => {
    await page.goto("/");
    await page.getByRole("button", { name: "Metas" }).click();
    await expect(page.getByRole("heading", { name: "Metas" })).toBeVisible();

    await page.getByRole("textbox", { name: /Título/i }).fill("Meta E2E");
    await page.getByRole("button", { name: /Adicionar meta/i }).click();
    await expect(page.getByText("Meta E2E")).toBeVisible();

    await page.getByRole("button", { name: "Tarefas" }).click();
    await page.getByRole("textbox", { name: /Título/i }).first().fill("Tarefa com meta");
    const goalSelect = page.getByLabel(/Meta/i);
    if (await goalSelect.isVisible()) {
      await goalSelect.selectOption({ label: "Meta E2E" });
    }
    await page.getByRole("button", { name: "Adicionar tarefa" }).click();
    await expect(page.getByText("Tarefa com meta")).toBeVisible();
  });

  test("criar etiqueta ao editar tarefa", async ({ page }) => {
    const tagName = `tag-e2e-${Date.now()}`;
    await page.goto("/");

    await page.getByRole("textbox", { name: /Título/i }).first().fill("Tarefa para tag");
    await page.getByRole("button", { name: "Adicionar tarefa" }).click();
    await expect(page.getByText("Tarefa para tag")).toBeVisible();

    await page.getByRole("button", { name: "Editar tarefa: Tarefa para tag" }).click();
    await page.getByLabel("Nome da nova etiqueta").fill(tagName);
    await page.getByRole("button", { name: "Adicionar" }).click();
    await expect(page.getByText(tagName)).toBeVisible();
  });
});

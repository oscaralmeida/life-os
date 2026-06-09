# Instructions

- Following Playwright test failed.
- Explain why, be concise, respect Playwright best practices.
- Provide a snippet of code with the fix, if possible.

# Test info

- Name: goals-tags.spec.ts >> Metas e etiquetas >> criar meta e vincular tarefa
- Location: tests\e2e\goals-tags.spec.ts:4:3

# Error details

```
Error: expect(locator).toBeVisible() failed

Locator: getByText('Meta E2E')
Expected: visible
Timeout: 10000ms
Error: element(s) not found

Call log:
  - Expect "toBeVisible" with timeout 10000ms
  - waiting for getByText('Meta E2E')

```

```yaml
- banner:
  - heading "LifeOS" [level=1]
  - paragraph: Gerenciamento de tarefas e metas
- navigation "Navegação principal":
  - button "Tarefas"
  - button "Metas"
  - button "Concluídas"
- main:
  - heading "Metas" [level=2]
  - paragraph: Objetivos de longo prazo. Vincule tarefas para acompanhar o progresso.
  - heading "Nova meta" [level=3]
  - text: Título *
  - textbox "Título *"
  - text: Descrição
  - textbox "Descrição"
  - alert: Não foi possível criar a meta.
  - button "Adicionar meta"
  - alert: Não foi possível carregar as metas.
```

# Test source

```ts
  1  | import { expect, test } from "@playwright/test";
  2  | 
  3  | test.describe("Metas e etiquetas", () => {
  4  |   test("criar meta e vincular tarefa", async ({ page }) => {
  5  |     await page.goto("/");
  6  |     await page.getByRole("button", { name: "Metas" }).click();
  7  |     await expect(page.getByRole("heading", { name: "Metas" })).toBeVisible();
  8  | 
  9  |     await page.getByRole("textbox", { name: /Título/i }).fill("Meta E2E");
  10 |     await page.getByRole("button", { name: /Adicionar meta/i }).click();
> 11 |     await expect(page.getByText("Meta E2E")).toBeVisible();
     |                                              ^ Error: expect(locator).toBeVisible() failed
  12 | 
  13 |     await page.getByRole("button", { name: "Tarefas" }).click();
  14 |     await page.getByRole("textbox", { name: /Título/i }).first().fill("Tarefa com meta");
  15 |     const goalSelect = page.getByLabel(/Meta/i);
  16 |     if (await goalSelect.isVisible()) {
  17 |       await goalSelect.selectOption({ label: "Meta E2E" });
  18 |     }
  19 |     await page.getByRole("button", { name: "Adicionar tarefa" }).click();
  20 |     await expect(page.getByText("Tarefa com meta")).toBeVisible();
  21 |   });
  22 | 
  23 |   test("criar etiqueta ao editar tarefa", async ({ page }) => {
  24 |     const tagName = `tag-e2e-${Date.now()}`;
  25 |     await page.goto("/");
  26 | 
  27 |     await page.getByRole("textbox", { name: /Título/i }).first().fill("Tarefa para tag");
  28 |     await page.getByRole("button", { name: "Adicionar tarefa" }).click();
  29 |     await expect(page.getByText("Tarefa para tag")).toBeVisible();
  30 | 
  31 |     await page.getByRole("button", { name: "Editar tarefa: Tarefa para tag" }).click();
  32 |     await page.getByLabel("Nome da nova etiqueta").fill(tagName);
  33 |     await page.getByRole("button", { name: "Adicionar" }).click();
  34 |     await expect(page.getByText(tagName)).toBeVisible();
  35 |   });
  36 | });
  37 | 
```
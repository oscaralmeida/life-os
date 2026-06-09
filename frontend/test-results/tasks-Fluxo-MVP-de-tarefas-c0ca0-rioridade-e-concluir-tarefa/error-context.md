# Instructions

- Following Playwright test failed.
- Explain why, be concise, respect Playwright best practices.
- Provide a snippet of code with the fix, if possible.

# Test info

- Name: tasks.spec.ts >> Fluxo MVP de tarefas (SC-004) >> criar, ordenar por prioridade e concluir tarefa
- Location: tests\e2e\tasks.spec.ts:4:3

# Error details

```
Error: expect(locator).toBeVisible() failed

Locator: getByText('Tarefa prioridade baixa')
Expected: visible
Timeout: 10000ms
Error: element(s) not found

Call log:
  - Expect "toBeVisible" with timeout 10000ms
  - waiting for getByText('Tarefa prioridade baixa')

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
  - heading "Tarefas pendentes" [level=2]
  - region "Filtros de tarefas":
    - heading "Filtros" [level=3]
    - group "Prioridade":
      - text: Prioridade
      - checkbox "Alta"
      - text: Alta
      - checkbox "Média"
      - text: Média
      - checkbox "Baixa"
      - text: Baixa
    - text: Vence até
    - textbox "Vence até"
    - text: Vence a partir de
    - textbox "Vence a partir de"
  - heading "Nova tarefa" [level=3]
  - text: Título *
  - textbox "Título *"
  - text: Descrição
  - textbox "Descrição"
  - text: Prioridade
  - combobox "Prioridade":
    - option "Alta"
    - option "Média" [selected]
    - option "Baixa"
  - text: Vencimento
  - textbox "Vencimento"
  - alert: Não foi possível criar a tarefa.
  - button "Adicionar tarefa"
  - alert: Não foi possível carregar as tarefas.
```

# Test source

```ts
  1  | import { expect, test } from "@playwright/test";
  2  | 
  3  | test.describe("Fluxo MVP de tarefas (SC-004)", () => {
  4  |   test("criar, ordenar por prioridade e concluir tarefa", async ({ page }) => {
  5  |     await page.goto("/");
  6  | 
  7  |     await expect(page.getByRole("heading", { name: "Tarefas pendentes" })).toBeVisible();
  8  | 
  9  |     await page.getByRole("textbox", { name: /Título/i }).first().fill("Tarefa prioridade baixa");
  10 |     await page.getByLabel("Prioridade").selectOption("low");
  11 |     await page.getByRole("button", { name: "Adicionar tarefa" }).click();
> 12 |     await expect(page.getByText("Tarefa prioridade baixa")).toBeVisible();
     |                                                             ^ Error: expect(locator).toBeVisible() failed
  13 | 
  14 |     await page.getByRole("textbox", { name: /Título/i }).first().fill("Tarefa prioridade alta");
  15 |     await page.getByLabel("Prioridade").selectOption("high");
  16 |     await page.getByRole("button", { name: "Adicionar tarefa" }).click();
  17 |     await expect(page.getByText("Tarefa prioridade alta")).toBeVisible();
  18 | 
  19 |     const titles = page.locator(".task-item-title");
  20 |     await expect(titles.first()).toHaveText("Tarefa prioridade alta");
  21 | 
  22 |     await page
  23 |       .getByRole("checkbox", { name: "Concluir tarefa: Tarefa prioridade alta" })
  24 |       .click();
  25 |     await expect(page.getByText("Tarefa prioridade alta")).not.toBeVisible();
  26 |     await expect(page.getByText("Tarefa prioridade baixa")).toBeVisible();
  27 | 
  28 |     await page.getByRole("button", { name: "Concluídas" }).click();
  29 |     await expect(page.getByRole("heading", { name: "Tarefas concluídas" })).toBeVisible();
  30 |     await expect(page.getByText("Tarefa prioridade alta")).toBeVisible();
  31 |   });
  32 | });
  33 | 
```
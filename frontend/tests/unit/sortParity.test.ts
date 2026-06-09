import { describe, expect, it } from "vitest";
import unsorted from "../fixtures/sort-parity/tasks-unsorted.json";
import expectedOrder from "../fixtures/sort-parity/expected-order.json";
import { sortTasks } from "../../src/domain/taskSort";
import type { Task } from "../../src/domain/types";

describe("sort parity (FR-003a)", () => {
  it("ordena fixtures compartilhadas igual ao backend", () => {
    const sorted = sortTasks(unsorted as Task[]);
    expect(sorted.map((t) => t.id)).toEqual(expectedOrder);
  });
});

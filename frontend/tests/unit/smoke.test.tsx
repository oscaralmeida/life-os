import type { ReactElement } from "react";
import { render, screen } from "@testing-library/react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import App from "../../src/App";

function renderWithProviders(ui: ReactElement) {
  const client = new QueryClient();
  return render(
    <QueryClientProvider client={client}>{ui}</QueryClientProvider>,
  );
}

describe("App", () => {
  it("renderiza o título LifeOS", () => {
    renderWithProviders(<App />);
    expect(screen.getByRole("heading", { name: /lifeos/i })).toBeInTheDocument();
  });
});

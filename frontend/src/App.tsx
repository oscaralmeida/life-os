import { useState } from "react";
import { CompletedPage } from "./pages/CompletedPage";
import { GoalsPage } from "./pages/GoalsPage";
import { TasksPage } from "./pages/TasksPage";

type AppRoute = "tarefas" | "metas" | "concluidas";

const ROUTES: { id: AppRoute; label: string }[] = [
  { id: "tarefas", label: "Tarefas" },
  { id: "metas", label: "Metas" },
  { id: "concluidas", label: "Concluídas" },
];

export default function App() {
  const [route, setRoute] = useState<AppRoute>("tarefas");

  return (
    <div className="app" data-testid="lifeos-app">
      <header className="app-header">
        <h1>LifeOS</h1>
        <p className="app-subtitle">Gerenciamento de tarefas e metas</p>
      </header>

      <nav className="app-nav" aria-label="Navegação principal">
        {ROUTES.map((item) => (
          <button
            key={item.id}
            type="button"
            className={route === item.id ? "nav-link active" : "nav-link"}
            aria-current={route === item.id ? "page" : undefined}
            onClick={() => setRoute(item.id)}
          >
            {item.label}
          </button>
        ))}
      </nav>

      <main className="app-main">
        {route === "tarefas" && <TasksPage />}
        {route === "metas" && <GoalsPage />}
        {route === "concluidas" && <CompletedPage />}
      </main>
    </div>
  );
}

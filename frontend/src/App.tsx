export default function App() {
  const apiBase = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080/api/v1";

  return (
    <main className="app">
      <header>
        <h1>LifeOS</h1>
        <p>Gerenciamento de tarefas e metas</p>
      </header>
      <section>
        <p>
          Ambiente de desenvolvimento pronto. API configurada em:{" "}
          <code>{apiBase}</code>
        </p>
      </section>
    </main>
  );
}

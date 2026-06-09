import type { ValidationErrorBody } from "../domain/types";

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080/api/v1";

export class ApiError extends Error {
  readonly status: number;
  readonly body: unknown;

  constructor(status: number, message: string, body: unknown) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.body = body;
  }

  isValidationError(): this is ApiError & { body: ValidationErrorBody } {
    return (
      this.status === 422 &&
      typeof this.body === "object" &&
      this.body !== null &&
      "detail" in this.body &&
      Array.isArray((this.body as ValidationErrorBody).detail)
    );
  }
}

export function getApiBaseUrl(): string {
  return API_BASE.replace(/\/$/, "");
}

export async function apiFetch<T>(
  path: string,
  options: RequestInit = {},
): Promise<T> {
  const url = `${getApiBaseUrl()}${path.startsWith("/") ? path : `/${path}`}`;
  const headers: HeadersInit = {
    Accept: "application/json",
    ...(options.body ? { "Content-Type": "application/json" } : {}),
    ...options.headers,
  };

  let response: Response;
  try {
    response = await fetch(url, { ...options, headers });
  } catch {
    throw new ApiError(
      0,
      "Não foi possível conectar à API. Verifique se o backend está em execução.",
      null,
    );
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const text = await response.text();
  const body = text ? (JSON.parse(text) as unknown) : null;

  if (!response.ok) {
    const message =
      response.status === 422
        ? "Erro de validação"
        : `Erro na API (${response.status})`;
    throw new ApiError(response.status, message, body);
  }

  return body as T;
}

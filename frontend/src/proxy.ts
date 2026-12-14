import { NextResponse, type NextRequest } from "next/server";

/** Header the backend checks (with grading.quota.edge-secret) before trusting the edge's client-IP header. */
export const EDGE_SECRET_HEADER = "x-edge-secret";

/**
 * Request headers for the backend: whatever the client sent for the secret header is dropped, then the real secret
 * is set when configured. Stays server-side; never expose the secret via a NEXT_PUBLIC_ variable.
 */
export function backendHeaders(incoming: Headers, secret: string | undefined): Headers {
  const headers = new Headers(incoming);
  headers.delete(EDGE_SECRET_HEADER);
  if (secret) {
    headers.set(EDGE_SECRET_HEADER, secret);
  }
  return headers;
}

export function proxy(request: NextRequest) {
  const base = (process.env.BACKEND_URL ?? "http://localhost:8080").replace(/\/+$/, "");
  const target = new URL(`${request.nextUrl.pathname}${request.nextUrl.search}`, base);
  return NextResponse.rewrite(target, {
    request: { headers: backendHeaders(request.headers, process.env.EDGE_SHARED_SECRET) },
  });
}

export const config = { matcher: "/api/:path*" };

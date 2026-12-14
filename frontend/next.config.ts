import type { NextConfig } from "next";

// /api/* is forwarded to BACKEND_URL by src/proxy.ts (runtime env, adds the edge secret header).
const nextConfig: NextConfig = {};

export default nextConfig;

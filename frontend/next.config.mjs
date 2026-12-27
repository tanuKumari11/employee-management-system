/** @type {import('next').NextConfig} */
const nextConfig = {
  output: 'export', // plain files in out/, so any free static host can serve them
  trailingSlash: true,
  reactCompiler: true,
  reactStrictMode: true,
};

export default nextConfig;

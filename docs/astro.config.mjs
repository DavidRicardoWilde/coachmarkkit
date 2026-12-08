import { defineConfig } from 'astro/config';

// The site and base come from the Pages workflow (`astro build --site … --base …`).
export default defineConfig({
  trailingSlash: 'always',
  // llms.txt and llms-full.txt read the README and the agent skill from the repository root.
  vite: { server: { fs: { allow: ['..'] } } },
});

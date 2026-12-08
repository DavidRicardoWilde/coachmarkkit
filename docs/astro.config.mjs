import { defineConfig } from 'astro/config';

// The site and base come from the Pages workflow (`astro build --site … --base …`).
export default defineConfig({
  trailingSlash: 'always',
});

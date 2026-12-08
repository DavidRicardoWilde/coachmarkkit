export const locales = ['en', 'zh-cn', 'zh-hant', 'ja', 'ko', 'es'] as const;
export type Locale = (typeof locales)[number];

export const sectionIds = [
  'start', 'agents', 'steps', 'styles', 'timing', 'once', 'events', 'inline', 'patterns', 'theming', 'custom', 'accessibility', 'localization', 'project',
] as const;
export type SectionId = (typeof sectionIds)[number];

export const sectionSlugs: Record<SectionId, string> = {
  start: 'get-started',
  agents: 'ai-agents',
  steps: 'steps',
  styles: 'styles',
  timing: 'timing',
  once: 'showing-once',
  events: 'events',
  inline: 'inline-tips',
  patterns: 'onboarding-patterns',
  theming: 'theming',
  custom: 'custom-styles',
  accessibility: 'accessibility',
  localization: 'localization',
  project: 'project',
};

export const repo = 'https://github.com/DavidRicardoWilde/coachmarkkit';

/** Joins a site path onto the configured base, so the site works under /coachmarkkit/ on GitHub Pages. */
export function url(path = ''): string {
  const base = import.meta.env.BASE_URL.replace(/\/$/, '');
  const clean = path.replace(/^\//, '');
  return `${base}/${clean}`;
}

export function localeHome(lang: Locale): string {
  return url(lang === 'en' ? '' : `${lang}/`);
}

export function sectionHref(lang: Locale, id: SectionId): string {
  return url(`${lang === 'en' ? '' : `${lang}/`}${sectionSlugs[id]}/`);
}

export const languageNames: Array<{ code: Locale; label: string; short: string; html: string }> = [
  { code: 'en', label: 'English', short: 'EN', html: 'en' },
  { code: 'zh-cn', label: '简体中文', short: '简体中文', html: 'zh-CN' },
  { code: 'zh-hant', label: '繁體中文', short: '繁體中文', html: 'zh-Hant' },
  { code: 'ja', label: '日本語', short: '日本語', html: 'ja' },
  { code: 'ko', label: '한국어', short: '한국어', html: 'ko' },
  { code: 'es', label: 'Español', short: 'Español', html: 'es' },
];

export interface UiStrings {
  docs: string;
  mainNav: string;
  sectionsNav: string;
  guides: string;
  onThisPage: string;
  search: { placeholder: string; label: string; empty: string };
  theme: { choose: string; light: string; dark: string; system: string };
  chooseLanguage: string;
  overview: string;
  sidebarNote: string;
  footer: string;
  viewSource: string;
  next: string;
  platform: { label: string; swift: string; kotlin: string; ios: string; android: string };
  gallery: { blocks: string; passThrough: string; caption: string };
}

export const ui: Record<Locale, UiStrings> = {
  en: {
    docs: 'Docs',
    mainNav: 'Main navigation',
    sectionsNav: 'Documentation sections',
    guides: 'GUIDES',
    onThisPage: 'ON THIS PAGE',
    search: { placeholder: 'Search docs…', label: 'Search documentation', empty: 'No matching sections' },
    theme: { choose: 'Choose theme', light: 'Light', dark: 'Dark', system: 'System' },
    chooseLanguage: 'Choose language',
    overview: 'About CoachMarkKit',
    sidebarNote: 'SwiftUI and Jetpack Compose',
    footer: 'CoachMarkKit · Coach marks and feature tours',
    viewSource: 'View source',
    next: 'Next',
    platform: { label: 'Platform', swift: 'SwiftUI', kotlin: 'Compose', ios: 'iOS', android: 'Android' },
    gallery: { blocks: 'Blocks the app', passThrough: 'App stays usable', caption: 'Captured from the demo apps on iPhone 17 (iOS) and Pixel 10 Pro (Android).' },
  },
  'zh-cn': {
    docs: '文档',
    mainNav: '主导航',
    sectionsNav: '文档章节',
    guides: '使用指南',
    onThisPage: '本页目录',
    search: { placeholder: '搜索文档…', label: '搜索文档', empty: '没有匹配的章节' },
    theme: { choose: '选择主题', light: '浅色', dark: '深色', system: '跟随系统' },
    chooseLanguage: '选择语言',
    overview: '项目介绍',
    sidebarNote: 'SwiftUI 与 Jetpack Compose',
    footer: 'CoachMarkKit · 新手引导与功能导览',
    viewSource: '查看源码',
    next: '下一节',
    platform: { label: '平台', swift: 'SwiftUI', kotlin: 'Compose', ios: 'iOS', android: 'Android' },
    gallery: { blocks: '遮挡应用', passThrough: '应用仍可操作', caption: '截取自 iPhone 17（iOS）和 Pixel 10 Pro（Android）上运行的示例应用。' },
  },
  'zh-hant': {
    docs: '文件',
    mainNav: '主導覽',
    sectionsNav: '文件章節',
    guides: '使用指南',
    onThisPage: '本頁目錄',
    search: { placeholder: '搜尋文件…', label: '搜尋文件', empty: '沒有符合的章節' },
    theme: { choose: '選擇主題', light: '淺色', dark: '深色', system: '跟隨系統' },
    chooseLanguage: '選擇語言',
    overview: '專案介紹',
    sidebarNote: 'SwiftUI 與 Jetpack Compose',
    footer: 'CoachMarkKit · 新手引導與功能導覽',
    viewSource: '查看原始碼',
    next: '下一節',
    platform: { label: '平台', swift: 'SwiftUI', kotlin: 'Compose', ios: 'iOS', android: 'Android' },
    gallery: { blocks: '遮擋 App', passThrough: 'App 仍可操作', caption: '擷取自 iPhone 17（iOS）與 Pixel 10 Pro（Android）上執行的示範 App。' },
  },
  ja: {
    docs: 'ドキュメント',
    mainNav: 'メインナビゲーション',
    sectionsNav: 'ドキュメントの各章',
    guides: 'ガイド',
    onThisPage: 'このページ',
    search: { placeholder: 'ドキュメントを検索…', label: 'ドキュメントを検索', empty: '一致するセクションがありません' },
    theme: { choose: 'テーマを選択', light: 'ライト', dark: 'ダーク', system: 'システムに合わせる' },
    chooseLanguage: '言語を選択',
    overview: 'CoachMarkKit について',
    sidebarNote: 'SwiftUI と Jetpack Compose',
    footer: 'CoachMarkKit · コーチマークと機能ツアー',
    viewSource: 'ソースを見る',
    next: '次へ',
    platform: { label: 'プラットフォーム', swift: 'SwiftUI', kotlin: 'Compose', ios: 'iOS', android: 'Android' },
    gallery: { blocks: 'アプリを覆う', passThrough: 'アプリを操作できる', caption: 'iPhone 17（iOS）と Pixel 10 Pro（Android）で実行したデモアプリから撮影。' },
  },
  ko: {
    docs: '문서',
    mainNav: '주 탐색',
    sectionsNav: '문서 섹션',
    guides: '가이드',
    onThisPage: '이 페이지',
    search: { placeholder: '문서 검색…', label: '문서 검색', empty: '일치하는 섹션이 없습니다' },
    theme: { choose: '테마 선택', light: '라이트', dark: '다크', system: '시스템 설정' },
    chooseLanguage: '언어 선택',
    overview: 'CoachMarkKit 소개',
    sidebarNote: 'SwiftUI 및 Jetpack Compose',
    footer: 'CoachMarkKit · 코치 마크와 기능 투어',
    viewSource: '소스 보기',
    next: '다음',
    platform: { label: '플랫폼', swift: 'SwiftUI', kotlin: 'Compose', ios: 'iOS', android: 'Android' },
    gallery: { blocks: '앱을 가림', passThrough: '앱 계속 사용 가능', caption: 'iPhone 17(iOS)과 Pixel 10 Pro(Android)에서 실행한 데모 앱에서 캡처했습니다.' },
  },
  es: {
    docs: 'Documentación',
    mainNav: 'Navegación principal',
    sectionsNav: 'Secciones de la documentación',
    guides: 'GUÍAS',
    onThisPage: 'EN ESTA PÁGINA',
    search: { placeholder: 'Buscar documentación…', label: 'Buscar documentación', empty: 'No hay secciones coincidentes' },
    theme: { choose: 'Elegir tema', light: 'Claro', dark: 'Oscuro', system: 'Sistema' },
    chooseLanguage: 'Seleccionar idioma',
    overview: 'Acerca de CoachMarkKit',
    sidebarNote: 'SwiftUI y Jetpack Compose',
    footer: 'CoachMarkKit · Coach marks y recorridos',
    viewSource: 'Ver código fuente',
    next: 'Siguiente',
    platform: { label: 'Plataforma', swift: 'SwiftUI', kotlin: 'Compose', ios: 'iOS', android: 'Android' },
    gallery: { blocks: 'Bloquea la app', passThrough: 'La app sigue usable', caption: 'Capturado de las apps de ejemplo en iPhone 17 (iOS) y Pixel 10 Pro (Android).' },
  },
};

import { url } from './i18n/ui';

const escape = (text: string) =>
  text.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');

/** Turns `code`, **bold** and [label](url) into HTML, escaping everything else. */
export function inline(text: string): string {
  const parts = text.split(/(`[^`]+`)/g);
  return parts
    .map((part) => {
      if (part.startsWith('`') && part.endsWith('`') && part.length > 1) {
        return `<code>${escape(part.slice(1, -1))}</code>`;
      }
      return escape(part)
        .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
        .replace(/\[([^\]]+)\]\(([^)\s]+)\)/g, (_, label: string, href: string) => {
          const external = /^https?:/.test(href);
          const target = href.startsWith('/') ? url(href) : href;
          return `<a href="${target}"${external ? ' rel="noreferrer"' : ''}>${label}</a>`;
        });
    })
    .join('');
}

const swiftKeywords = new Set(['import', 'struct', 'class', 'final', 'let', 'var', 'func', 'some', 'private', 'static', 'extension', 'return', 'in', 'switch', 'case', 'init', 'self', 'true', 'false', 'nil', 'if', 'else', 'guard', '@State']);
const kotlinKeywords = new Set(['import', 'fun', 'val', 'var', 'class', 'object', 'private', 'override', 'when', 'is', 'return', 'true', 'false', 'null', 'if', 'else', 'in', '@Composable']);

/** A small highlighter: comments, strings, keywords and type names. Enough for the samples here. */
export function highlight(code: string, language: 'swift' | 'kotlin' | 'plain'): string {
  if (language === 'plain') {
    return code.split('\n').map((line) => (line.trimStart().startsWith('#') ? `<span class="comment">${escape(line)}</span>` : escape(line))).join('\n');
  }
  const keywords = language === 'swift' ? swiftKeywords : kotlinKeywords;
  const token = /(\/\/[^\n]*)|("(?:[^"\\]|\\.)*")|(@?[A-Za-z_][A-Za-z0-9_]*)/g;
  let html = '';
  let last = 0;
  for (const match of code.matchAll(token)) {
    const index = match.index ?? 0;
    html += escape(code.slice(last, index));
    const [text, comment, string, word] = match;
    if (comment) html += `<span class="comment">${escape(comment)}</span>`;
    else if (string) html += `<span class="str">${escape(string)}</span>`;
    else if (word && keywords.has(word)) html += `<span class="kw">${escape(word)}</span>`;
    else if (word && /^[A-Z]/.test(word)) html += `<span class="type">${escape(word)}</span>`;
    else html += escape(text);
    last = index + text.length;
  }
  return html + escape(code.slice(last));
}

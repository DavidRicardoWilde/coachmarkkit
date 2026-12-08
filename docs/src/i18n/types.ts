import type { SampleKey } from '../code';
import type { SectionId } from './ui';

/**
 * One piece of a page. Text supports a little inline markup:
 * `code`, **bold** and [label](https://link).
 */
export type Block =
  | { p: string }
  | { h3: string }
  | { code: SampleKey }
  | { list: string[] }
  | { callout: string; icon?: string }
  | { table: { head: string[]; rows: string[][] } }
  | { cards: Array<{ pill: string; title: string; text: string }> }
  | { gallery: Array<{ shot: string; name: string; text: string; blocks: boolean }> }
  | { links: Array<{ label: string; href: string }> };

export interface Section {
  /** The sidebar label, also the page title. */
  label: string;
  eyebrow: string;
  title: string;
  description: string;
  blocks: Block[];
}

export interface Content {
  meta: { title: string; description: string };
  hero: {
    breadcrumb: [string, string];
    kicker: string;
    titleStart: string;
    titleEmphasis: string;
    copy: string;
    cta: string;
    art: { eyebrow: string; title: string; message: string; button: string; caption: string };
  };
  overview: Section;
  sections: Record<SectionId, Section>;
}

import type { Content } from '../types';
import type { Locale } from '../ui';
import en from './en';
import es from './es';
import ja from './ja';
import ko from './ko';
import zhCn from './zh-cn';
import zhHant from './zh-hant';

export const content: Record<Locale, Content> = { en, 'zh-cn': zhCn, 'zh-hant': zhHant, ja, ko, es };

import { describe, expect, it } from 'vitest';

import { formatVersion, FRONTEND_VERSION } from './config';

describe('config version formatting', () => {
  it('formats base version with optional GitHub build number as <version>+<buildNumber>', () => {
    expect(formatVersion('1.0.0', '42')).toBe('1.0.0+42');
    expect(formatVersion('1.2.3', '  108  ')).toBe('1.2.3+108');
    expect(formatVersion('1.0.0', '')).toBe('1.0.0');
    expect(formatVersion('1.0.0', '   ')).toBe('1.0.0');
    expect(formatVersion('1.0.0', null)).toBe('1.0.0');
    expect(formatVersion('1.0.0', undefined)).toBe('1.0.0');
    expect(formatVersion('', '5')).toBe('dev+5');
  });

  it('exposes a non-empty FRONTEND_VERSION from package.json', () => {
    expect(FRONTEND_VERSION).toMatch(/^\d+\.\d+\.\d+(\+.+)?$/);
  });
});

import { describe, expect, it, vi } from 'vitest';

import { checkForClientUpdate } from './useClientUpdateCheck';

function jsonResponse(body: unknown, status = 200): Response {
  return {
    ok: status >= 200 && status < 300,
    status,
    json: async () => body,
  } as Response;
}

describe('checkForClientUpdate', () => {
  it('returns the remote version when a newer build is deployed', async () => {
    const fetchMock = vi.fn<typeof fetch>().mockResolvedValueOnce(
      jsonResponse({ version: '1.0.0+42' }),
    );

    const nextVersion = await checkForClientUpdate('1.0.0+41', fetchMock, '/version.json');
    expect(nextVersion).toBe('1.0.0+42');
    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringMatching(/^\/version\.json\?t=\d+$/),
      expect.objectContaining({ cache: 'no-store' }),
    );
  });

  it('returns null when remote version matches current version', async () => {
    const fetchMock = vi.fn<typeof fetch>().mockResolvedValueOnce(
      jsonResponse({ version: '1.0.0+41' }),
    );

    await expect(checkForClientUpdate('1.0.0+41', fetchMock, '/version.json')).resolves.toBeNull();
  });

  it('returns null cleanly on HTTP errors, malformed JSON, or network failures', async () => {
    const httpErrorFetch = vi.fn<typeof fetch>().mockResolvedValueOnce(jsonResponse({}, 404));
    await expect(
      checkForClientUpdate('1.0.0+41', httpErrorFetch, '/version.json'),
    ).resolves.toBeNull();

    const emptyVersionFetch = vi.fn<typeof fetch>().mockResolvedValueOnce(
      jsonResponse({ version: '   ' }),
    );
    await expect(
      checkForClientUpdate('1.0.0+41', emptyVersionFetch, '/version.json'),
    ).resolves.toBeNull();

    const offlineFetch = vi.fn<typeof fetch>().mockRejectedValueOnce(new Error('offline'));
    await expect(
      checkForClientUpdate('1.0.0+41', offlineFetch, '/version.json'),
    ).resolves.toBeNull();
  });
});

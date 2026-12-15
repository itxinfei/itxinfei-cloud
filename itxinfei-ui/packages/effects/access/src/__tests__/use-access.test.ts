import { beforeEach, describe, expect, it, vi } from 'vitest';

import { useAccess } from '../use-access';

const { accessStore, userStore } = vi.hoisted(() => ({
  accessStore: { accessCodes: [] as string[] },
  userStore: { userRoles: [] as string[] },
}));

vi.mock('@vben/stores', () => ({
  useAccessStore: () => accessStore,
  useUserStore: () => userStore,
}));

vi.mock('@vben/preferences', () => ({
  preferences: { app: { accessMode: 'mixed' } },
  updatePreferences: vi.fn(),
}));

function setAccessCodes(codes: string[]) {
  accessStore.accessCodes = codes;
}

describe('useAccess.hasAccessByCodes', () => {
  beforeEach(() => {
    setAccessCodes([]);
    userStore.userRoles = [];
  });

  it('命中具体权限码时返回 true', () => {
    setAccessCodes(['SYSTEM_USER_ADD', 'SYSTEM_USER_DELETE']);
    expect(useAccess().hasAccessByCodes(['SYSTEM_USER_ADD'])).toBe(true);
  });

  it('未命中权限码时返回 false', () => {
    setAccessCodes(['SYSTEM_USER_ADD']);
    expect(useAccess().hasAccessByCodes(['SYSTEM_ROLE_ADD'])).toBe(false);
  });

  it('后端下发 "*" 通配符时放行全部权限码', () => {
    setAccessCodes(['*']);
    expect(useAccess().hasAccessByCodes(['SYSTEM_ROLE_ADD'])).toBe(true);
  });

  it('后端下发 "*:*:*" 通配符时放行全部权限码', () => {
    setAccessCodes(['*:*:*']);
    expect(useAccess().hasAccessByCodes(['SYSTEM_ROLE_ADD'])).toBe(true);
  });

  it('权限码为空时返回 false', () => {
    setAccessCodes(['SYSTEM_USER_ADD']);
    expect(useAccess().hasAccessByCodes([])).toBe(false);
  });
});

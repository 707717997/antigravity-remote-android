'use strict';
const fs = require('fs');
const path = require('path');
const { execFileSync } = require('child_process');

const PROJ_DIR = 'E:\\Google\\antigravity-remote-apk';
const CONFIG_PATH = path.join(PROJ_DIR, 'quota_gist_config.json');
const OUT_PATH = path.join(PROJ_DIR, 'quota_public.json');
const SRC_PATH = path.join(process.env.LOCALAPPDATA || '', 'AntigravityContextMeter', 'accounts_v1.json');

function formatNow() {
  const d = new Date();
  const pad = n => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
}

function buildSafeQuotaPayload() {
  if (!fs.existsSync(SRC_PATH)) {
    throw new Error('accounts_v1.json not found');
  }
  const raw = JSON.parse(fs.readFileSync(SRC_PATH, 'utf8'));
  const activeEmail = typeof raw.activeAccountEmail === 'string' ? raw.activeAccountEmail.trim() : '';
  const accountsObj = raw.accounts && typeof raw.accounts === 'object' ? raw.accounts : {};

  const accounts = [];
  for (const emailKey of Object.keys(accountsObj)) {
    const a = accountsObj[emailKey];
    if (!a || typeof a !== 'object') continue;
    const email = String(a.email || emailKey || '').trim();
    if (!email) continue;
    const qs = a.quotaSnapshot && typeof a.quotaSnapshot === 'object' ? a.quotaSnapshot : {};
    const rawPools = Array.isArray(qs.pools) ? qs.pools : [];

    const pools = rawPools.map(p => ({
      title: String(p.title || p.poolKey || 'Model Pool'),
      buckets: (Array.isArray(p.buckets) ? p.buckets : []).map(b => ({
        windowLabel: String(b.windowLabel || b.windowKey || ''),
        percentText: String(b.percentText || (typeof b.remainingFraction === 'number' ? Math.round(b.remainingFraction * 100) + '%' : '--')),
        remainingFraction: typeof b.remainingFraction === 'number' ? Number(b.remainingFraction.toFixed(4)) : null,
        resetTimeText: b.resetTimeText ? String(b.resetTimeText) : '',
        countdownText: b.countdownText ? String(b.countdownText) : '',
        isExhausted: Boolean(b.isExhausted)
      }))
    }));

    accounts.push({
      email,
      name: String(a.name || email.split('@')[0]),
      tierName: String(a.tierName || qs.planTierName || ''),
      isActive: activeEmail.toLowerCase() === email.toLowerCase(),
      fetchedAtMs: Number(qs.fetchedAtMs || a.lastQuotaUpdatedAtMs || 0),
      pools
    });
  }

  // Sort active account first
  accounts.sort((x, y) => (y.isActive ? 1 : 0) - (x.isActive ? 1 : 0));

  return {
    schemaVersion: 1,
    updatedAt: formatNow(),
    activeAccountEmail: activeEmail,
    accounts
  };
}

function main() {
  const payload = buildSafeQuotaPayload();
  const jsonText = JSON.stringify(payload, null, 2);
  fs.writeFileSync(OUT_PATH, jsonText, 'utf8');

  let cfg = {};
  if (fs.existsSync(CONFIG_PATH)) {
    try { cfg = JSON.parse(fs.readFileSync(CONFIG_PATH, 'utf8')); } catch {}
  }

  const ghBin = 'C:\\Users\\JIE\\scoop\\shims\\gh.exe';
  if (!cfg.gistId) {
    const out = execFileSync(ghBin, ['gist', 'create', OUT_PATH, '--desc', 'Antigravity Remote Quota Snapshot (non-sensitive)'], {
      encoding: 'utf8'
    }).trim();
    const m = /\/([a-f0-9]+)$/i.exec(out);
    if (!m) throw new Error('Failed to parse gist ID from: ' + out);
    cfg.gistId = m[1];
    cfg.gistUrl = out;
    const rawUrl = execFileSync(ghBin, ['api', `/gists/${cfg.gistId}`, '--jq', '.files["quota_public.json"].raw_url'], {
      encoding: 'utf8'
    }).trim();
    // Use stable gist raw URL without commit SHA so it always returns latest!
    cfg.rawUrl = rawUrl.replace(/\/raw\/[a-f0-9]+\//i, '/raw/');
    fs.writeFileSync(CONFIG_PATH, JSON.stringify(cfg, null, 2), 'utf8');
    console.log('Created secret gist:', cfg.gistId, 'rawUrl:', cfg.rawUrl);
  } else {
    execFileSync(ghBin, ['gist', 'edit', cfg.gistId, '-a', OUT_PATH], { encoding: 'utf8' });
    console.log('Updated secret gist:', cfg.gistId, 'at', payload.updatedAt);
  }
}

main();

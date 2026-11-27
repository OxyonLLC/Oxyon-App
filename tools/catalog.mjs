// Oxyon Hub product registry (Phase E, owner-approved 2026-11-26): the Hub's Explore is built from this list,
// so a new product, service or project is one row here, not a redesign. Names, summaries and pages come from the
// website's registry (oxyon.io src/data/ecosystem.json) when the product is there; site rows name a page that must
// exist on the website. `android` = the app's package (Open when installed), `play` = its Google Play listing
// (offered when not installed), `announced:false` = shown only when that app is already installed.
// Run: node tools/catalog.mjs (check) | node tools/catalog.mjs --write (regenerate assets).
import assert from 'node:assert/strict'
import { readFileSync, writeFileSync, existsSync } from 'node:fs'

const site = new URL('../../Oxyon-WEBSITE/oxyon-io-site/', import.meta.url)
const assets = new URL('../app/src/main/assets/', import.meta.url)
const {items} = JSON.parse(readFileSync(new URL('src/data/ecosystem.json', site)))
const PACKAGE = /^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$/

// [id, category, status, action, extra]: extra.from = 'ecosystem' (default) or a site row {name, description, path}.
const rows = [
  ['oxyon-docs', 'Start here', 'Free', 'Read the docs', {name: 'Oxyon documentation', description: 'Start here: what XL1 is, the explorer, the API, the wallet, and running a producer.', path: '/docs/'}],
  ['early-access', 'Start here', 'Sign up', 'Choose what to join', {name: 'Early access and testing', description: 'Test new apps before release and hear first about new projects. You choose what you join.', path: '/form/'}],
  ['oxyon-companion', 'Apps', 'Testing', 'Learn more', {name: 'Oxyon Companion', description: 'A pet that watches a real XL1 block producer and celebrates every block it wins.', path: '/xl1/producers/', android: 'com.oxyon.companion', announced: false}],
  ['oxyon-wallet', 'Apps', 'See current availability', 'Visit product page', {android: 'io.oxyon.wallet', play: 'io.oxyon.wallet'}],
  ['oxyon-blitz', 'Apps', 'Beta', 'Visit product page', {android: 'io.oxyon.blitz', play: 'io.oxyon.blitz'}],
  ['winlew', 'Apps', 'Community', 'Visit WinLEW', {android: 'co.winlew.app'}],
  ['xl1-chain-viewer', 'XL1 network', 'Public viewer', 'Open Chain Viewer', {}],
  ['producer-observatory', 'XL1 network', 'Public viewer', 'Open the producer rankings', {name: 'Producer Observatory', description: 'Rankings, races and health for every XL1 block producer, live.', path: '/xl1/producers/'}],
  ['xl1-staking', 'XL1 network', 'Read-only', 'Open the staking dashboard', {name: 'Staking dashboard', description: 'Producer staking on XL1, read from the chain. Nothing to sign.', path: '/xl1/staking/'}],
  ['evidence-explorer', 'Verification', 'Public viewer', 'Open Evidence Explorer', {}],
  ['oxyonode', 'Build', 'Free, open source', 'Read the OxyoNode guide', {name: 'XL1 OxyoNode', description: 'Turn a Raspberry Pi into an XL1 block producer, with a dashboard and alerts.', path: '/docs/oxyonode/'}],
  ['oxyon-api', 'Build', 'Free', 'Read the API docs', {name: 'Free Oxyon API', description: 'Read-only XL1 data from Oxyon: no key, open to every app. Observed data, not verified evidence.', path: '/docs/developers/api-v1/'}],
]
const pageExists = (path) => {
  const clean = path.replace(/^\//, '')
  return [clean, clean + 'index.html', clean + '/index.html', clean.replace(/\.html$/, '') + '.html'].some(p => existsSync(new URL('src/pages/' + p, site)))
}
const entries = rows.map(([id, category, status, action, extra], order) => {
  let name = extra.name, description = extra.description, path = extra.path
  if (!extra.name) {
    const item = items.find(item => item.id === id)
    assert.ok(item?.public && item.usable, id + ' requires public, usable catalog evidence')
    ;({name, summary: description, page: path} = item)
  }
  assert.ok(name && description && path, id + ': name, description and page required')
  assert.ok(pageExists(path), id + ': ' + path + ' is not a page on the website')
  for (const p of [extra.android, extra.play]) if (p) assert.match(p, PACKAGE, id + ': bad package ' + p)
  return {id, name, category, description, status, path, action, order,
    ...(extra.android ? {android: extra.android} : {}), ...(extra.play ? {play: extra.play} : {}),
    announced: extra.announced !== false, enabled: true}
})
entries.splice(entries.findIndex(e => e.id === 'oxyon-api') + 1, 0, {id: 'xl1-head-api', name: 'XL1 chain head API', category: 'Build',
  description: 'Inspect the latest observed block and network pace.', status: 'Public read API',
  path: '/api/xl1/v1/mainnet/head', action: 'Open Mainnet response', order: entries.length, announced: true, enabled: true})
assert.equal(new Set(entries.map(entry => entry.id)).size, entries.length)
for (const {path} of entries) {
  assert.match(path, /^\/(?:[a-zA-Z0-9_-]+\/)*(?:[a-zA-Z0-9_-]+(?:\.html)?)?$/)
}
const registry = JSON.stringify({version: 2, entries}, null, 2) + '\n'
const fixture = readFileSync(new URL('tests/fixtures/api-v1/head.json', site))
const observation = JSON.parse(fixture)
assert.equal(observation.net, 'mainnet')
assert.ok(Number.isSafeInteger(observation.head.n) && observation.meta.generatedAt > 0)
for (const [name, content] of [['registry.json',registry], ['head.json',fixture]]) {
  const dest = new URL(name, assets)
  if (process.argv.includes('--write')) writeFileSync(dest, content)
  else assert.deepEqual(readFileSync(dest), Buffer.from(content), name + ' differs from reviewed inputs')
}
console.log(entries.length + ' registry entries and Mainnet fixture verified')

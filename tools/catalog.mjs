import assert from 'node:assert/strict'
import { readFileSync, writeFileSync } from 'node:fs'

const site = new URL('../../Oxyon-WEBSITE/oxyon-io-site/', import.meta.url)
const assets = new URL('../app/src/main/assets/', import.meta.url)
const {items} = JSON.parse(readFileSync(new URL('src/data/ecosystem.json', site)))
const cards = [
  ['xl1-chain-viewer', 'Network intelligence', 'Public viewer', 'Open Chain Viewer'],
  ['oxyon-wallet', 'Wallet', 'See current availability', 'Visit product page'],
  ['oxyon-blitz', 'Game', 'Beta', 'Visit product page'],
  ['evidence-explorer', 'Verification', 'Public viewer', 'Open Evidence Explorer']
]
const entries = cards.map(([id, category, status, action]) => {
  const item = items.find(item => item.id === id)
  assert.ok(item?.public && item.usable, id + ' requires public, usable catalog evidence')
  return {id, name: item.name, category, description: item.summary, status,
    path: item.page, action, enabled: true}
})
entries.splice(1, 0, {id: 'xl1-head-api', name: 'XL1 chain head API', category: 'Developer API',
  description: 'Inspect the latest observed block and network pace.', status: 'Public read API',
  path: '/api/xl1/v1/mainnet/head', action: 'Open Mainnet response', enabled: true})
assert.equal(new Set(entries.map(entry => entry.id)).size, entries.length)
for (const {path} of entries) {
  assert.match(path, /^\/(?:[a-zA-Z0-9_-]+\/)*(?:[a-zA-Z0-9_-]+(?:\.html)?)?$/)
}
const registry = JSON.stringify({version: 1, entries}, null, 2) + '\n'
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

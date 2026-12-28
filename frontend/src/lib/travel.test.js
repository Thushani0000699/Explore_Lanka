import test from 'node:test';
import assert from 'node:assert/strict';
import { filterPackages, recordId, money } from './travel.js';
const items = [{ packageId: 1, packageName: 'Hill Country', price: 36500, duration: 4, destination: { name: 'Ella', location: 'Uva', category: 'Nature' } }, { packageId: 2, packageName: 'Coastal Escape', price: 28000, duration: 3, destination: { name: 'Mirissa', location: 'South', category: 'Beach' } }];
test('search matches destination and location case-insensitively', () => { assert.deepEqual(filterPackages(items, { q: 'ELLA' }).map(x => x.packageId), [1]); assert.equal(filterPackages(items, { q: 'south' }).length, 1); });
test('budget, category and duration combine rather than override each other', () => { assert.deepEqual(filterPackages(items, { category: 'Beach', budget: '30000', duration: '3' }).map(x => x.packageId), [2]); assert.equal(filterPackages(items, { category: 'Nature', budget: '30000' }).length, 0); });
test('empty filters retain all packages and missing relations do not crash', () => { assert.equal(filterPackages(items, {}).length, 2); assert.equal(filterPackages([{ price: 5 }], { category: 'Nature' }).length, 0); });
test('record IDs and currency formatting', () => { assert.equal(recordId({ bookingId: 12 }), 12); assert.equal(recordId({ id: 4 }), 4); assert.match(money(28000), /28,000/); });

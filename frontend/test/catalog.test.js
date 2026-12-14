import test from "node:test";
import assert from "node:assert/strict";
import { filterChallenges, nextChallenge, progressKey } from "../src/catalog.js";

const items = [
  { id: "a", category: "PATTERN", difficulty: "BEGINNER" },
  { id: "b", category: "SYSTEM_DESIGN", difficulty: "BEGINNER" },
  { id: "c", category: "SYSTEM_DESIGN", difficulty: "ADVANCED" },
];

test("filters intersect and can return an empty list", () => {
  assert.deepEqual(filterChallenges(items, {}), items);
  const difficulty = "ADVANCED";
  assert.deepEqual(filterChallenges(items, { category: "PATTERN", difficulty }), []);
  assert.deepEqual(filterChallenges(items, { category: "SYSTEM_DESIGN", difficulty }), [items[2]]);
});

test("next wraps within the filtered list and skips completed tasks", () => {
  const visible = filterChallenges(items, { category: "SYSTEM_DESIGN" });
  assert.equal(nextChallenge(visible, "c", { c: true }).id, "b");
  assert.equal(nextChallenge(visible, "c", { b: true, c: true }), undefined);
  assert.equal(nextChallenge(items, "a", { b: true }).id, "c");
});

test("only incompatible revisions get new draft and completion keys", () => {
  assert.equal(progressKey(items[0]), "a");
  assert.equal(progressKey({ id: "a", revision: 1 }), "a");
  assert.equal(progressKey({ id: "a", revision: 2 }), "a:v2");
});

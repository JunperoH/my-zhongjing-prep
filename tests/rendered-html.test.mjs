import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import test from "node:test";

async function render() {
  const workerUrl = new URL("../dist/server/index.js", import.meta.url);
  workerUrl.searchParams.set("test", `${process.pid}-${Date.now()}`);
  const { default: worker } = await import(workerUrl.href);

  return worker.fetch(
    new Request("http://localhost/", {
      headers: { accept: "text/html" },
    }),
    {
      ASSETS: {
        fetch: async () => new Response("Not found", { status: 404 }),
      },
    },
    {
      waitUntil() {},
      passThroughOnException() {},
    },
  );
}

test("server-renders the Chinese study planner", async () => {
  const response = await render();
  assert.equal(response.status, 200);
  assert.match(response.headers.get("content-type") ?? "", /^text\/html\b/i);

  const html = await response.text();
  assert.match(html, /<html[^>]*lang="zh-CN"/i);
  assert.match(html, /<title>稳稳上岸｜2026中级经济师学习计划<\/title>/i);
  assert.match(html, /2026 中级经济师/);
  assert.match(html, /49章知识地图/);
  assert.match(html, /106(?:<!-- -->)?天动态路线图/);
  assert.match(html, /本机离线计算/);
  assert.match(html, /本机自动保存/);
  assert.doesNotMatch(html, /Your site is taking shape|Building your site/);
});

test("keeps the weighted chapter schedule complete and phase-aware", async () => {
  const page = await readFile(new URL("../app/page.tsx", import.meta.url), "utf8");
  const android = await readFile(
    new URL(
      "../android/app/src/main/java/com/steady/economist/StudyData.java",
      import.meta.url,
    ),
    "utf8",
  );
  const androidActivity = await readFile(
    new URL(
      "../android/app/src/main/java/com/steady/economist/MainActivity.java",
      import.meta.url,
    ),
    "utf8",
  );

  const webChapters = page.match(/\{ subject: "(?:basis|building)", number:/g) ?? [];
  const webBasis = page.match(/\{ subject: "basis", number:/g) ?? [];
  const webBuilding = page.match(/\{ subject: "building", number:/g) ?? [];
  assert.equal(webChapters.length, 49);
  assert.equal(webBasis.length, 37);
  assert.equal(webBuilding.length, 12);

  assert.match(page, /const chapterMinuteOverrides/);
  assert.match(page, /const partProfiles/);
  assert.match(page, /const firstPassBatches/);
  assert.match(page, /buildFirstPassSchedule/);
  assert.match(page, /MIN_PLAN_DAYS = 75/);
  assert.match(page, /MIN_CRAM_DAYS = 21/);
  assert.match(page, /allocatePhaseDays/);
  assert.match(page, /baseCapacityForDate/);
  assert.match(page, /还是抱佛脚吧/);
  assert.match(page, /连应急计划都来不及了/);
  assert.match(page, /1·3·7 回顾/);
  assert.match(page, /reinforcementTasks/);
  assert.match(page, /mockTasks/);
  assert.match(page, /sprintTasks/);

  assert.match(android, /FIRST_PASS_BATCHES/);
  assert.match(android, /buildFirstPassSchedule/);
  assert.match(android, /relatedEntities/);
  assert.match(android, /MIN_PLAN_DAYS = 75/);
  assert.match(android, /MIN_CRAM_DAYS = 21/);
  assert.match(android, /allocatePhaseDays/);
  assert.match(android, /baseCapacityForDate/);
  assert.match(android, /Cram plan boundary is invalid/);
  assert.match(android, /Last-resort boundary is invalid/);
  assert.match(androidActivity, /还是抱佛脚吧/);
  assert.match(androidActivity, /计划已按考试日期在本机重新计算/);
});

import assert from 'node:assert/strict';

const FRONTEND_URL = (process.env.FRONTEND_URL || 'https://geneco-frontend.vercel.app').replace(/\/+$/, '');
const BACKEND_URL = (process.env.BACKEND_URL || 'https://geneco-backend.vercel.app').replace(/\/+$/, '');

let passed = 0;
let failed = 0;

async function runCase(name, fn) {
  const start = Date.now();
  try {
    await fn();
    passed++;
    console.log(`PASS [${Date.now() - start}ms] ${name}`);
  } catch (err) {
    failed++;
    console.error(`FAIL [${Date.now() - start}ms] ${name}: ${err.message}`);
  }
}

async function apiJson(path, options = {}, base = FRONTEND_URL) {
  const res = await fetch(`${base}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options
  });
  const text = await res.text();
  let body;
  try {
    body = JSON.parse(text);
  } catch {
    body = text;
  }
  return { status: res.status, headers: res.headers, body };
}

console.log(`\nRunning GenEco E2E Workflow Suite`);
console.log(`Frontend Proxy URL: ${FRONTEND_URL}`);
console.log(`Backend Direct URL: ${BACKEND_URL}\n`);

await runCase('TC-01: Frontend pages & static assets load with HTTP 200 and no broken placeholders', async () => {
  const paths = [
    '/',
    '/index.html',
    '/pay-equity-tracker.html',
    '/economic-opportunity-marketplace.html',
    '/policy-simulator.html',
    '/advocacy-hub.html',
    '/login.html',
    '/css/styles.css',
    '/js/config.js',
    '/js/api.js',
    '/js/ui.js'
  ];
  for (const p of paths) {
    const res = await fetch(`${FRONTEND_URL}${p}`);
    assert.equal(res.status, 200, `Expected 200 for ${p}, got ${res.status}`);
    const body = await res.text();
    assert.ok(body.length > 100, `Expected non-empty body for ${p}`);
    assert.equal(body.includes('/api/placeholder'), false, `Found broken placeholder in ${p}`);
  }
});

await runCase('TC-02: Health & platform stats via Vercel proxy rewrite (/api/*)', async () => {
  const health = await apiJson('/api/health');
  assert.equal(health.status, 200);
  assert.equal(health.body.status, 'UP');
  assert.equal(health.body.service, 'geneco-backend');

  const stats = await apiJson('/api/stats');
  assert.equal(stats.status, 200);
  assert.ok(stats.body.companiesTracked >= 500);
  assert.ok(stats.body.opportunitiesCount >= 5);
  assert.ok(stats.body.storiesCount >= 5);
  assert.ok(stats.body.campaignsCount >= 3);
});

await runCase('TC-03: Auth registration, stateless JWT /me, demo login, and negative 401 checks', async () => {
  const uniqueEmail = `e2e_${Date.now()}@geneco.org`;
  const reg = await apiJson('/api/auth/register', {
    method: 'POST',
    body: JSON.stringify({
      name: 'Maya Lin, PhD',
      email: uniqueEmail,
      password: 'StrongPassword2026!'
    })
  });
  assert.equal(reg.status, 201);
  assert.ok(reg.body.token);
  assert.equal(reg.body.user.email, uniqueEmail);

  const me = await apiJson('/api/auth/me', {
    headers: { Authorization: `Bearer ${reg.body.token}` }
  });
  assert.equal(me.status, 200);
  assert.equal(me.body.email, uniqueEmail);
  assert.equal(me.body.name, 'Maya Lin, PhD');

  const demo = await apiJson('/api/auth/demo', { method: 'POST', body: '{}' });
  assert.equal(demo.status, 200);
  assert.equal(demo.body.user.email, 'demo@geneco.org');

  const badLogin = await apiJson('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ email: 'demo@geneco.org', password: 'wrong-password' })
  });
  assert.equal(badLogin.status, 401);

  const badToken = await apiJson('/api/auth/me', {
    headers: { Authorization: 'Bearer invalid.token.here' }
  });
  assert.equal(badToken.status, 401);
});

await runCase('TC-04: Pay Equity Tracker stats, industry/region filters, salary comparison & validation', async () => {
  const stats = await apiJson('/api/pay-equity/stats');
  assert.equal(stats.status, 200);
  assert.ok(Array.isArray(stats.body.industryBreakdown) && stats.body.industryBreakdown.length >= 4);

  const byInd = await apiJson('/api/pay-equity/industry/tech');
  assert.equal(byInd.status, 200);
  assert.ok(byInd.body.length >= 1);

  const cmp = await apiJson('/api/pay-equity/compare', {
    method: 'POST',
    body: JSON.stringify({
      jobTitle: 'Senior Software Engineer',
      industry: 'tech',
      experience: 6,
      salary: 95000,
      gender: 'female',
      location: 'San Francisco, CA',
      saveSubmission: false
    })
  });
  assert.equal(cmp.status, 200);
  assert.equal(cmp.body.industry, 'Technology');
  assert.ok(cmp.body.maleAverage > 0);
  assert.ok(cmp.body.femaleAverage > 0);
  assert.ok(cmp.body.insight.includes('Senior Software Engineer'));

  const invalid = await apiJson('/api/pay-equity/compare', {
    method: 'POST',
    body: JSON.stringify({ jobTitle: 'Engineer', industry: 'tech', salary: -100, location: 'NYC' })
  });
  assert.equal(invalid.status, 400);
});

await runCase('TC-05: Opportunity Marketplace search, filter, pagination, apply & 404 handling', async () => {
  const page0 = await apiJson('/api/opportunities?page=0&size=6');
  assert.equal(page0.status, 200);
  assert.equal(page0.body.items.length, 6);
  assert.equal(page0.body.hasMore, true);

  const grants = await apiJson('/api/opportunities?type=grant&sortBy=deadline');
  assert.equal(grants.status, 200);
  assert.ok(grants.body.items.length >= 1);
  assert.ok(grants.body.items.every((item) => item.type === 'Grant'));

  const apply = await apiJson('/api/opportunities/opp-1/apply', {
    method: 'POST',
    body: JSON.stringify({
      applicantName: 'Priya Sharma',
      applicantEmail: 'priya@example.org',
      note: 'Applying from Vercel E2E test suite.'
    })
  });
  assert.equal(apply.status, 201);
  assert.ok(apply.body.message.includes('TechForward'));

  const notFound = await apiJson('/api/opportunities/does-not-exist');
  assert.equal(notFound.status, 404);
});

await runCase('TC-06: Policy Simulator list, run simulation, and side-by-side comparison', async () => {
  const list = await apiJson('/api/policy-simulator');
  assert.equal(list.status, 200);
  assert.ok(list.body.length >= 2);

  const sim = await apiJson('/api/policy-simulator/simulate', {
    method: 'POST',
    body: JSON.stringify({
      name: 'Parental Leave E2E',
      policyType: 'parental-leave',
      focus: 'Corporate',
      investment: 500000,
      timeframe: 5,
      intensity: 'moderate'
    })
  });
  assert.equal(sim.status, 200);
  assert.equal(sim.body.labels.length, 6);
  assert.ok(sim.body.roiPercentage > 0);

  const cmp = await apiJson('/api/policy-simulator/compare?simulation1Id=sim-equal-pay-default&simulation2Id=sim-childcare-default', {
    method: 'POST',
    body: '{}'
  });
  assert.equal(cmp.status, 200);
  assert.equal(cmp.body.simulation1.id, 'sim-equal-pay-default');
  assert.equal(cmp.body.simulation2.id, 'sim-childcare-default');
  assert.equal(typeof cmp.body.deltas.roiDeltaPct, 'number');
});

await runCase('TC-07: Advocacy Hub stories, support, comments, campaigns, and newsletter', async () => {
  const stories = await apiJson('/api/advocacy/stories?sortBy=popular');
  assert.equal(stories.status, 200);
  assert.ok(stories.body.length >= 5);

  const created = await apiJson('/api/advocacy/stories', {
    method: 'POST',
    body: JSON.stringify({
      title: 'Anonymous Pay Band Victory',
      category: 'Salary Negotiations',
      content: 'Sharing our successful team-wide compensation parity audit.',
      isAnonymous: true
    })
  });
  assert.equal(created.status, 201);
  assert.equal(created.body.author, 'Anonymous');
  assert.equal(created.body.isAnonymous, true);

  const support = await apiJson('/api/advocacy/stories/story-1/support', { method: 'PUT' });
  assert.equal(support.status, 200);
  assert.ok(support.body.supports >= 25);

  const comment = await apiJson('/api/advocacy/stories/story-1/comments', {
    method: 'POST',
    body: JSON.stringify({ userId: 'E2E Reviewer', text: 'Great progress!' })
  });
  assert.equal(comment.status, 200);
  assert.ok(comment.body.comments.length >= 2);

  const campaigns = await apiJson('/api/advocacy/campaigns');
  assert.equal(campaigns.status, 200);
  assert.ok(campaigns.body.length >= 3);

  const joined = await apiJson('/api/advocacy/campaigns/camp-1/join', { method: 'POST', body: '{}' });
  assert.equal(joined.status, 200);
  assert.ok(joined.body.currentSupporters >= 3841);

  const sub = await apiJson('/api/advocacy/newsletter/subscribe', {
    method: 'POST',
    body: JSON.stringify({ email: `e2e_${Date.now()}@geneco.org` })
  });
  assert.equal(sub.status, 200);
  assert.equal(sub.body.subscribed, true);
});

await runCase('TC-08: Direct backend CORS check for frontend origin', async () => {
  const res = await apiJson('/api/health', {
    headers: { Origin: FRONTEND_URL }
  }, BACKEND_URL);
  assert.equal(res.status, 200);
  assert.equal(res.headers.get('access-control-allow-origin'), FRONTEND_URL);
});

console.log(`\nSummary: ${passed} passed, ${failed} failed\n`);
if (failed > 0) process.exit(1);

/**
 * GenEco API Client with auth token management, error normalization,
 * and automatic retry on serverless cold starts.
 */
(function () {
  const TOKEN_KEY = 'geneco_auth_token';
  const USER_KEY = 'geneco_auth_user';

  function getBaseUrl() {
    return (window.GENECO_CONFIG && window.GENECO_CONFIG.API_BASE_URL) || '/api';
  }

  function getToken() {
    return window.localStorage.getItem(TOKEN_KEY) || '';
  }

  function getCurrentUser() {
    try {
      const raw = window.localStorage.getItem(USER_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  }

  function setSession(token, user) {
    if (token) window.localStorage.setItem(TOKEN_KEY, token);
    if (user) window.localStorage.setItem(USER_KEY, JSON.stringify(user));
  }

  function clearSession() {
    window.localStorage.removeItem(TOKEN_KEY);
    window.localStorage.removeItem(USER_KEY);
  }

  async function request(path, options = {}, retryOnColdStart = true) {
    const url = `${getBaseUrl()}${path.startsWith('/') ? path : '/' + path}`;
    const headers = Object.assign({ 'Content-Type': 'application/json' }, options.headers || {});
    const token = getToken();
    if (token && !headers.Authorization) {
      headers.Authorization = `Bearer ${token}`;
    }

    const controller = new AbortController();
    const timeoutMs = options.timeoutMs || 15000;
    const timer = setTimeout(() => controller.abort(), timeoutMs);

    try {
      const res = await fetch(url, Object.assign({}, options, {
        headers,
        signal: controller.signal
      }));
      clearTimeout(timer);

      const contentType = res.headers.get('content-type') || '';
      const data = contentType.includes('application/json') ? await res.json() : await res.text();

      if (!res.ok) {
        const message = (data && typeof data === 'object' && data.message)
          ? data.message
          : `Request failed (${res.status})`;
        const err = new Error(message);
        err.status = res.status;
        err.data = data;
        throw err;
      }

      hideColdStartBanner();
      return data;
    } catch (err) {
      clearTimeout(timer);
      const isNetworkOrAbort = err.name === 'AbortError' || err.message === 'Failed to fetch';
      if (isNetworkOrAbort && retryOnColdStart) {
        showColdStartBanner();
        await new Promise((r) => setTimeout(r, 2000));
        return request(path, Object.assign({}, options, { timeoutMs: 25000 }), false);
      }
      throw err;
    }
  }

  function showColdStartBanner() {
    const banner = document.getElementById('apiStatusBanner');
    if (banner) {
      banner.textContent = 'Connecting to GenEco API — if our server is waking from sleep, this can take a few seconds...';
      banner.classList.add('show');
    }
  }

  function hideColdStartBanner() {
    const banner = document.getElementById('apiStatusBanner');
    if (banner) {
      banner.classList.remove('show');
    }
  }

  window.GenEcoAPI = {
    getToken,
    getCurrentUser,
    setSession,
    clearSession,
    get: (path) => request(path, { method: 'GET' }),
    post: (path, body) => request(path, { method: 'POST', body: JSON.stringify(body || {}) }),
    put: (path, body) => request(path, { method: 'PUT', body: body ? JSON.stringify(body) : undefined })
  };
})();

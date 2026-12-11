/**
 * GenEco Frontend Configuration
 *
 * Deployment notes:
 * - Locally on localhost/127.0.0.1 (ports 3000, 5500, 8080, etc.): talks to http://localhost:8080/api
 * - Override anytime via `?api=http://localhost:8085/api` (saved for session) or `window.GENECO_API_URL`.
 * - On Vercel: uses `/api` (proxied to your Vercel backend project via `vercel.json` rewrites).
 */
(function () {
  const params = new URLSearchParams(window.location.search);
  const queryApi = params.get('api');
  if (queryApi) {
    window.sessionStorage.setItem('geneco_api_url_session', queryApi);
  }

  const host = window.location.hostname;
  const isLocal = !host || host === 'localhost' || host === '127.0.0.1';
  const sessionOverride = window.sessionStorage.getItem('geneco_api_url_session');
  const storedOverride = window.localStorage.getItem('geneco_api_url');

  const defaultApiBase = isLocal
    ? 'http://localhost:8080/api'
    : '/api';

  window.GENECO_CONFIG = {
    API_BASE_URL: (window.GENECO_API_URL || sessionOverride || storedOverride || defaultApiBase).replace(/\/+$/, '')
  };
})();

(function () {
  const originalFetch = window.fetch;

  window.fetch = function (input, init) {
    if (typeof input === 'string' && input.startsWith('/api/')) {
      let token = null;
      try {
        token = localStorage.getItem('dripclub_token');
      } catch (e) {
      }

      if (token) {
        init = init || {};
        const headers = new Headers(init.headers);
        if (!headers.has('Authorization')) {
          headers.set('Authorization', 'Bearer ' + token);
        }
        init.headers = headers;
      }
    }

    return originalFetch.call(this, input, init);
  };
})();

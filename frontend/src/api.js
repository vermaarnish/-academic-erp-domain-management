export async function api(path, options = {}) {

  const response = await fetch(path, {
    credentials: 'same-origin',
    ...options
  });

  if (!response.ok) {

    const error = await response.json()
      .catch(() => ({}));

    const message = error.errors
      ? Object.values(error.errors).join(', ')
      : error.message || `Request failed: ${response.status}`;

    throw Object.assign(
      new Error(message),
      { status: response.status }
    );
  }

  if (response.status === 204) {
    return null;
  }

  return response.json();
}


// For POST, PUT and DELETE requests

export async function secureApi(path, method, body) {

  const csrf = await api('/api/auth/csrf');

  return api(path, {
    method: method,

    headers: {
      'Content-Type': 'application/json',
      [csrf.headerName]: csrf.token
    },

    body: body === undefined
      ? undefined
      : JSON.stringify(body)
  });
}
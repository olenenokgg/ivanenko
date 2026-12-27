async function request(path, options) {
  const response = await fetch('/contact' + path, options);
  if (!response.ok) {
    const error = await response.json().catch(() => null);
    throw new Error(error?.message || 'Не удалось выполнить запрос. Проверьте подключение к серверу.');
  }
  if (response.status !== 204) return response.json();
}

export function listContacts(query, signal) {
  return request('/all?q=' + encodeURIComponent(query), { signal });
}

export function saveContact(id, fields) {
  return request(id ? '/' + id : '', {
    method: id ? 'PUT' : 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(fields),
  });
}

export function deleteContact(id) {
  return request('/' + id, { method: 'DELETE' });
}

async function csrfFetch(url, options = {}) {
    const token = document.querySelector('meta[name="_csrf"]').content;
    const header = document.querySelector('meta[name="_csrf_header"]').content;
    const headers = new Headers(options.headers);
    headers.set(header, token);
    return fetch(url, {...options, headers});
}

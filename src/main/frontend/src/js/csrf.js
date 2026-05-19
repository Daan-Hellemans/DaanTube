/**
 * Reusable ECMAScript Module (ESM) for fetching Spring Security CSRF metadata.
 */

export function getCsrfToken() {
    const meta = document.querySelector('meta[name=\'_csrf\']')
    return meta ? meta.getAttribute('content') : ''
}

export function getCsrfHeader() {
    const meta = document.querySelector('meta[name=\'_csrf_header\']')
    return meta ? meta.getAttribute('content') : ''
}

export function getCsrfHeaders() {
    const token = getCsrfToken()
    const header = getCsrfHeader()
    if (token && header) {
        return { [header]: token }
    }
    return {}
}

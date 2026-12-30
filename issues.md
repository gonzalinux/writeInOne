# WriteInOne (`writeinone.com` & Hosted Blogs) — Audit Issues

**Audited:** 2026-12-30  
**Lighthouse (desktop):** Accessibility 100 · Best Practices 100 · SEO 100 · **CLS 0.873** · LCP 129 ms

> **Already fixed:** `/owner` public exposure.

## GDPR (RGPD) & Spanish LSSI-CE
- [ ] **Public user registration (`/admin/register`) has no Privacy Policy, Terms of Service, or consent notice:** Violates GDPR Art. 13 and LSSI-CE Art. 10. Add Privacy Policy, Terms of Service, and Legal Notice (*Aviso Legal*) links to the landing page footer and registration form.
- [ ] **External Google Font (`Habibi`):** Loaded from `fonts.googleapis.com` / `fonts.gstatic.com` without consent. Self-host `.woff2` locally (fixes both EU GDPR IP-transfer concern and high CLS).

## Performance & Headers
- [ ] **High CLS (`0.873`):** Caused by the `Habibi` webfont swap after initial paint. Self-hosting + `font-display: swap` with fallback metric overrides (`size-adjust`) will eliminate it.
- [ ] **`content-language` header mismatch:** Returns `content-language: es-ES` HTTP header on the English `/` page (`<html lang="en">`).
- [ ] **HTML served uncompressed (5.3 kB):** Enable gzip/brotli compression in Spring Boot (`server.compression.enabled=true`).

## Endpoints & Hosted Blogs
- [ ] **`/swagger-ui.html` returns `502 Bad Gateway`:** Should return `404` publicly if disabled/internal.
- [ ] **`blog.inceptiondb.io`:** 1 console `404` resource error on page load — inspect and fix missing asset.
- [ ] **`gonzalo-leon.site/blog`:** 2 broken cover images (`/img/blog/claude-code.webp`, `/img/blog/spring_security.jpg`) fail to load.

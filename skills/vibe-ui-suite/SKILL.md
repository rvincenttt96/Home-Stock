---
name: vibe-ui-suite
description: Contract-driven UI engineering, WCAG 2.2 AA contrast gates, OLED dark-cockpit surfaces, Persian RTL & BiDi isolation, mobile 390px zero-overflow, and pre-delivery syntax verification from omid-io/vibe-ui-suite. Use alongside emil-design-eng on all frontend and UI tasks for Ghazal Academy.
---

# Vibe UI Suite — Ghazal Academy Frontend Contract

Source: `https://github.com/omid-io/vibe-ui-suite`
Full references bundled in this skill:
- `references/AGENT_LITE.md` (Core Engineering Directives)
- `references/RTL.md` (Persian RTL & BiDi Specification)
- `references/AGENTS.md` (Workspace Architecture)

## Core Directives (Combined with `emil-design-eng`)

1. **Visual Surfaces & WCAG 2.2 AA Contrast (`>= 4.5:1`)**
   - Dark cockpit surfaces: `#0b0f19` / `#0f172a` with subtle specular top edge `inset 0 1px 0 rgba(255, 255, 255, 0.08)` and hairline borders (`rgba(255, 255, 255, 0.08–0.14)`). Never flat pitch-black or low-contrast muddy grey text.
   - Light surfaces (when light mode is requested): `#ffffff` / `#f8fafc`, borders `#e2e8f0`, text `#0f172a` / `#334155`.
   - Use crisp inline SVG icons instead of raw hallucinated emojis for navigation, badges, and status indicators.
   - No cosmetic-only patches: fix underlying spatial rhythm, padding scales, and responsive grid hierarchy.

2. **Persian RTL & BiDi Isolation (`references/RTL.md`)**
   - Wrap mixed-direction tokens — Latin terms (`Fall 3`, `B2`), phone numbers, tracking IDs (`trackId`, `refNumber`), URLs, and timestamps — in `<bdi>` or `dir="ltr"` spans so parentheses and numerals never reorder.
   - Prefer CSS logical properties (`margin-inline-start`, `padding-inline`, `inset-inline-start`, `text-align: start`) over physical `left`/`right` where possible.
   - All numeric KPIs, currency amounts, timers, and table figures MUST use `font-variant-numeric: tabular-nums`.

3. **Responsive Integrity (Desktop `1440px` & Mobile `390px`)**
   - Zero horizontal overflow (`0px` overflow) on mobile `390px` viewports; tables live inside `overflow-x: auto` containers, headers wrap cleanly (`flex-wrap: wrap`), and forms/modals stay within viewport bounds.

4. **Motion & Tactile Polish (Reconciled with `emil-design-eng`)**
   - Use explicit CSS transitions (`transform`, `opacity`, `background-color`, `border-color`) with `cubic-bezier(0.23, 1, 0.32, 1)` — never `transition: all`.
   - Tactile press feedback (`:active { transform: scale(0.97); }`) and mandatory `@media (prefers-reduced-motion: reduce)` override.

5. **Pre-Delivery Verification**
   - Validate JS/PHP syntax before deployment (`node -c` / `php -l`) and verify live HTTP 200 without fatal/parse errors.

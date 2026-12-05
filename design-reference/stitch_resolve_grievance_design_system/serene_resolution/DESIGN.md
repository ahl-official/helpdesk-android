---
name: Serene Resolution
colors:
  surface: '#FFFFFF'
  surface-dim: '#cddafa'
  surface-bright: '#f9f9ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f1f3ff'
  surface-container: '#e8edff'
  surface-container-high: '#e0e8ff'
  surface-container-highest: '#d7e2ff'
  on-surface: '#0e1b33'
  on-surface-variant: '#434654'
  inverse-surface: '#243049'
  inverse-on-surface: '#edf0ff'
  outline: '#737685'
  outline-variant: '#c3c6d6'
  surface-tint: '#0f56d0'
  primary: '#0046b2'
  on-primary: '#ffffff'
  primary-container: '#205ed8'
  on-primary-container: '#dee4ff'
  inverse-primary: '#b2c5ff'
  secondary: '#2d59bb'
  on-secondary: '#ffffff'
  secondary-container: '#7197fd'
  on-secondary-container: '#002d79'
  tertiary: '#3f4f65'
  on-tertiary: '#ffffff'
  tertiary-container: '#57677e'
  on-tertiary-container: '#d6e6ff'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#dae2ff'
  primary-fixed-dim: '#b2c5ff'
  on-primary-fixed: '#001849'
  on-primary-fixed-variant: '#003fa3'
  secondary-fixed: '#dae2ff'
  secondary-fixed-dim: '#b2c5ff'
  on-secondary-fixed: '#001849'
  on-secondary-fixed-variant: '#0240a2'
  tertiary-fixed: '#d3e4fe'
  tertiary-fixed-dim: '#b7c8e1'
  on-tertiary-fixed: '#0b1c30'
  on-tertiary-fixed-variant: '#38485d'
  background: '#F7F9FC'
  on-background: '#0e1b33'
  surface-variant: '#d7e2ff'
  text-body: '#46556D'
  border: '#DFE6F0'
  status-success: '#14805E'
  status-warning: '#A16207'
  status-error: '#C03939'
  dark-background: '#0B111B'
  dark-surface: '#131C2E'
  dark-border: '#1E2C44'
  dark-text-heading: '#F1F5F9'
  dark-text-body: '#94A3B8'
  dark-text-muted: '#64748B'
typography:
  headline-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 36px
    letterSpacing: -0.02em
  headline-lg-mobile:
    fontFamily: Plus Jakarta Sans
    fontSize: 26px
    fontWeight: '700'
    lineHeight: 34px
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 24px
  body-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  body-strong:
    fontFamily: Plus Jakarta Sans
    fontSize: 16px
    fontWeight: '600'
    lineHeight: 24px
  label-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
  label-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
    letterSpacing: 0.02em
  caption:
    fontFamily: Plus Jakarta Sans
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 16px
  code-mono:
    fontFamily: JetBrains Mono
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  gutter: 1.25rem
  gutter-compact: 1rem
  margin: 1.25rem
  margin-compact: 1rem
  space-xxs: 0.25rem
  space-xs: 0.5rem
  space-sm: 0.75rem
  space-md: 1rem
  space-lg: 1.5rem
  space-xl: 2rem
---

## Brand & Style

This design system is tailored for sensitive workplace grievance reporting and resolution across iOS and Android. The brand posture balances calm institutional reliability, total visual discretion, and consumer-grade clarity inspired by Linear and high-end fintech tools. The objective is to de-escalate anxiety, establish uncompromised trust, and avoid the visual hostility, visual noise, and administrative friction of traditional enterprise HR portals.

### Design Archetype: Minimalist Utility & Modern Calm
- **Zero Gamification:** Strictly omit decorative flourishes, congratulatory banners, celebratory micro-animations, or confetti. Visual feedback is restrained and clinical.
- **Discreet Clarity:** Sensitive workplace contexts demand subdued layouts, generous whitespace, confident typographic balance, and unambiguous progressive disclosure.
- **Accessible Assurance:** Clear structural boundaries, predictable interaction targets, and calm semantic color application instill psychological safety throughout the entire reporting lifecycle.

## Colors

The palette establishes an emotional baseline of confidence, neutrality, and professional restraint. Light mode serves as the primary experience, with an equivalent dark semantic mapping engineered for low-light, high-discretion environments.

### Color Rules & Application
- **Interactive Focus:** `#205ED8` is strictly reserved for primary forward actions, focal selection highlights, and creator-level primary pathways. `#1749AB` acts as the active/pressed state and signals supervisory governance.
- **Typographic Hierarchy:** Apply `#17243C` exclusively for titles and key section headers. `#46556D` handles standard content bodies, forms, and message threads. `#64748B` is applied to contextual labels, IDs, counters, and supporting metadata.
- **Non-Reliance on Color:** Color is never the solitary indicator of state. All statuses, flags, and alerts must be accompanied by explicit text tokens and standardized outline iconography.
- **Surface Contrast:** In light mode, `#FFFFFF` containers rest directly on `#F7F9FC` backing planes, separated by 1px `#DFE6F0` borders to maintain edge definition without heavy drops.

## Typography

The type system prioritizes high-legibility geometry and calm, balanced proportions. Plus Jakarta Sans brings a crisp humanist finish that softens administrative tension, paired with a dedicated monospaced voice for tracking identifiers.

### Implementation Guidelines
- **Optical Insets:** Screen titles (`headline-lg`) sit with comfortable breathing room below safe-area bars to establish a calm conversational entry point.
- **Identifiers & Tracking:** Ticket IDs (e.g., `GRV-4092`), timestamps, and hash metadata utilize `code-mono` or `label-sm` with tight tracking to signal technical precision.
- **Form Readability:** Input fields, step-by-step disclosures, and dialog descriptions default strictly to `body-lg` (16px) to avoid automated browser zooming on mobile viewports.

## Layout & Spacing

Layout geometry follows an exact 4-point rhythmic grid mapped natively to mobile viewports between 360dp and 430dp.

### Layout Rules
- **Canvas Margins:** Standard screen edges adhere strictly to `margin: 1.25rem` (20dp). On narrow viewports (360dp or below), the system fluidly contracts to `margin-compact: 1rem` (16dp).
- **Spatial Rhythm:**
  - `space-xxs` (4dp): Tight inline icon-label pairings, status badge gaps.
  - `space-xs` (8dp): Pill padding, vertical badge insets, metadata block offsets.
  - `space-sm` (12dp): Input field internal padding, sequential list item gaps.
  - `space-md` (16dp): Default internal card padding, standard structural stacks.
  - `space-lg` (24dp): Section division offsets, screen title bottom margins.
  - `space-xl` (32dp): Major macro block separation.
- **Touch Targets:** Any interactive area—including text actions, chevron selectors, back hitboxes, and check controls—must maintain an absolute minimum touch boundary of `48 × 48dp`, regardless of visual icon size.

## Elevation & Depth

Visual hierarchy rejects excessive, dark, or multi-tiered shadows, opting instead for structural containment through crisp boundaries and subtle tonal separation.

### Layer Architecture
1. **Base Layer (0dp):** System background `#F7F9FC`.
2. **Container Layer (1dp):** Structural cards, form blocks, and list containers set in `#FFFFFF` with a single 1px solid border (`#DFE6F0`). No drop shadow is applied to static cards.
3. **Floating Bar & Navigation (4dp):** Sticky footer actions and dynamic bottom bars rely on an ultra-soft, tinted ambient lift: `0px 4px 20px -2px rgba(23, 36, 60, 0.06)`, framed by a top border (`#DFE6F0`).
4. **Modal Layer (16dp):** Contextual action sheets, filter drawers, and bottom modals utilize an ambient envelope of `0px -8px 32px rgba(23, 36, 60, 0.10)`, accompanied by a system backdrop overlay of `rgba(23, 36, 60, 0.40)` with subtle backdrop blur.

## Shapes

The shape vocabulary uses friendly, approachable curvatures that avoid overly playful pill motifs across standard card surfaces.

### Radius Scale
- **Cards & Summary Surfaces:** `rounded-lg` (16dp / 1rem) ensures structural softness without sacrificing layout efficiency.
- **Inputs & Standard Action Elements:** `rounded` (12dp / 0.75rem) provides ergonomic thumb recognition across buttons, select menus, and OTP fields.
- **Status Chips & Pills:** Fully circular radii (`9999px`) are dedicated exclusively to metadata chips, status indicators, and notification badges.
- **Borders:** Continuous 1px vector strokes across all card and container edges. Radii must remain internally concentric when nesting (e.g., a card with 16dp radius containing a 12dp child with 4dp internal margin).

## Components

### Buttons & Interactive Controls
- **Primary Button:** `#205ED8` background, `#FFFFFF` text, 12dp corner radius, 48dp minimum height. Active/pressed state transitions to `#1749AB` within 100ms.
- **Secondary Button:** Transparent background, 1px solid `#DFE6F0`, `#17243C` text. Active state surfaces `#F7F9FC`.
- **Destructive/Resolution Rejection:** Pale red fill (`rgba(192, 57, 57, 0.08)`), `#C03939` text, zero border. Reserved strictly for creator-led resolution rejection or dispute actions.

### Status Chips & Badges
- **Structure:** Pill container (`rounded-full`), height 26dp, horizontal padding 10dp.
- **Typography:** `label-sm` (12dp font size, 500 weight).
- **Icon Pairing:** Always include a 14dp monoline status icon to the left of the text label.
- **Tonal Treatments:**
  - *Submitted / Active:* Light blue fill (`#205ED8` at 10% opacity) with `#205ED8` foreground.
  - *Under Review / In Progress:* Neutral blue-gray fill (`#46556D` at 10% opacity) with `#17243C` foreground.
  - *Action / Reply Needed:* Muted amber fill (`#A16207` at 10% opacity) with `#A16207` foreground.
  - *Resolved:* Subdued emerald fill (`#14805E` at 10% opacity) with `#14805E` foreground.
  - *Needs Revision:* Pale red fill (`#C03939` at 10% opacity) with `#C03939` foreground.

### Input Fields & Selectors
- **Bounding Container:** Height 52dp, background `#FFFFFF`, border 1px solid `#DFE6F0`, radius 12dp, horizontal padding 16dp.
- **States:**
  - *Focused:* 1.5px border `#205ED8` with zero outer glowing rings.
  - *Error:* 1.5px border `#C03939`, helper text shifts to `#C03939` with an inline error icon.
- **Discretionary Shield (Sensitive Fields):** Native toggle to obscure inputs during form completion in shared workplace environments.

### Cards & Ticket Modules
- **Base Surface:** 16dp border radius, `#FFFFFF` background, 1px `#DFE6F0` perimeter border. Padding standard is 16dp.
- **Progressive Stepper Card:** Header displays category alongside clear sequence indicators (e.g., "Step 2 of 3"). Body fields disclose dynamically without jarring page shifts.
- **Contextual Action Modals:** Bottom-pinned sheets with 20dp top rounded corners, 4dp handle bar centered at the top (`#DFE6F0`), and clear primary action buttons pinned to thumb reach above safe areas.
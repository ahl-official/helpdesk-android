# VoiceUp – Design System Specification

## Visual Philosophy
Modern, minimal, professional, calm, and uncluttered native Android application. Inspired by Linear, Things 3, and modern fintech tools. Designed for maximum discretion, high legibility, and effortless progressive disclosure.

## Color Palette (Serene Resolution)

### Primary & Action Colors
- **Primary / Action Foci:** `#205ED8` (Light) / `#205ED8` (Dark accent)
- **Primary Container:** `#205ED8`
- **On Primary / Text:** `#FFFFFF`
- **Active / Pressed State:** `#1749AB`

### Surface & Background (Light Mode)
- **Background:** `#F7F9FC`
- **Surface / Card Base:** `#FFFFFF`
- **Surface Container High:** `#E0E8FF`
- **Border / Divider:** `#DFE6F0`
- **Text Main / Headings:** `#17243C`
- **Text Body / Content:** `#46556D`
- **Text Secondary / Muted:** `#64748B`

### Surface & Background (Dark Mode)
- **Dark Background:** `#0B111B`
- **Dark Surface:** `#131C2E`
- **Dark Border:** `#1E2C44`
- **Dark Headings:** `#F1F5F9`
- **Dark Body:** `#94A3B8`
- **Dark Muted:** `#64748B`

### Semantic Status Tokens
- **Success / Closed:** `#14805E` (Fill opacity 10%, text `#14805E`)
- **Warning / Action Needed:** `#A16207` (Fill opacity 10%, text `#A16207`)
- **Error / Rejection:** `#C03939` (Fill opacity 10%, text `#C03939`)
- **Active / Submitted:** `#205ED8` (Fill opacity 10%, text `#205ED8`)
- **In Progress / Review:** `#46556D` (Fill opacity 10%, text `#17243C`)

## Typography (Plus Jakarta Sans)
- **Headline Large:** 26sp, Bold (Weight 700), Line Height 34sp
- **Headline Medium:** 20sp, SemiBold (Weight 600), Line Height 28sp
- **Headline Small:** 18sp, SemiBold (Weight 600), Line Height 24sp
- **Body Large / Strong:** 16sp, Regular (400) / SemiBold (600), Line Height 24sp
- **Body Medium:** 14sp, Regular (400), Line Height 20sp
- **Label Medium:** 14sp, Medium (500), Line Height 20sp
- **Label Small:** 12sp, Medium (500), Line Height 16sp
- **Caption:** 12sp, Regular (400), Line Height 16sp
- **Monospace (Ticket IDs):** JetBrains Mono / Monospace, 12sp, Weight 500

## Component Token Specs
- **Primary Buttons:** Height 52-56dp, Radius 12dp, Fill `#205ED8`, Text `#FFFFFF`, Min Touch Target 48dp.
- **Input Fields:** Height 52dp, Radius 12dp, Border 1px `#DFE6F0`, Focused 1.5px `#205ED8`.
- **Cards & Surfaces:** Radius 16dp, Border 1px `#DFE6F0`, Background `#FFFFFF` (Light) / `#131C2E` (Dark).
- **Status Chips:** Height 26dp, Radius 9999dp (full pill), Horizontal Padding 10dp, Icon 14dp.
- **Bottom Sheets:** Top Radius 20dp, Handle Bar 4dp × 32dp (`#DFE6F0`), Scrim `rgba(23, 36, 60, 0.40)`.
- **Screen Margins:** 20dp (Standard), 16dp (Compact viewports <= 360dp).

## Motion & Frame Performance
- 120 FPS target budget: ~8.33 ms per frame.
- Compose Native Animations (`AnimatedVisibility`, `animateContentSize`, spring physics for sheets).
- Respect reduced motion settings.

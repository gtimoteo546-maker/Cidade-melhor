# Design System Specification: The Civic Pulse

## 1. Overview & Creative North Star
The Creative North Star for this design system is **"The Digital Concierge."** 

In urban reporting, users are often in high-friction environments—dealing with infrastructure failures or safety concerns. The UI must not add to that friction with rigid grids or aggressive borders. Instead, we employ a "Soft-Modernist" aesthetic that feels authoritative yet approachable. By moving away from "template-style" card-on-gray layouts and embracing **Tonal Layering**, we create an experience that feels like a premium utility. We break the standard mobile grid through intentional white space and overlapping floating elements, suggesting an interface that lives *above* the map, not just on top of it.

---

## 2. Colors & Surface Philosophy

### The Palettes
*   **Primary (Trust & Action):** `primary (#005bbf)` and `primary_container (#1a73e8)`. Use these to signal the "authority" of the city’s response.
*   **Secondary (Attention):** `secondary (#805600)` and `secondary_container (#fdaf0a)`. These are reserved for alerts, high-priority reports, and status highlights.
*   **Tertiary (Success):** `tertiary (#006b4c)` used exclusively for "Resolved" states to provide a calming, finality-driven visual cue.
*   **Neutral/Surface:** A sophisticated range from `surface_container_lowest (#ffffff)` to `surface_dim (#d7dae0)`.

### The "No-Line" Rule
**Explicit Instruction:** Do not use 1px solid borders to define sections. Layouts must be partitioned using background color shifts. A `surface_container_low` section sitting on a `surface` background provides enough contrast to signify a boundary without the visual "noise" of a line.

### Surface Hierarchy & Nesting
Treat the UI as a physical stack of semi-translucent sheets. 
*   **Level 0:** `surface` (The base layer/Map layer).
*   **Level 1:** `surface_container_low` (The main content area).
*   **Level 2:** `surface_container_lowest` (Floating cards and primary input zones).

### The "Glass & Gradient" Rule
To elevate the app beyond a generic service tool, use **Glassmorphism** for persistent floating elements (like a bottom navigation bar or a search overlay). Use a backdrop-blur (12px-20px) combined with `surface_variant` at 70% opacity. 
*   **Signature Texture:** Apply a subtle linear gradient from `primary` to `primary_container` on main "Report" buttons to give them a tactile, "pressable" depth.

---

## 3. Typography: Editorial Authority
We utilize a dual-typeface system to balance technical precision with human-centric legibility.

*   **Headlines (Manrope):** Chosen for its geometric modernism. Use `display-md` and `headline-lg` for impactful headers. This creates a bold, editorial feel that commands attention.
*   **Body & Labels (Inter):** The industry standard for legibility. Use `body-md` for general reporting text and `label-sm` for metadata.
*   **Hierarchy Tip:** Use `on_surface_variant` for secondary labels to create a "grayed-out" effect that keeps the user's eye focused on primary data points (the `on_surface` text).

---

## 4. Elevation & Depth

### The Layering Principle
Depth is achieved through the **Tonal Scale**. Rather than using shadows for everything, place a `surface_container_highest` element behind a `surface_container_lowest` button. The 10% value shift creates "Natural Contrast."

### Ambient Shadows
When an element must float (e.g., a "Current Location" FAB), use the following shadow spec:
*   **Color:** `on_surface` at 6% opacity.
*   **Blur:** 24px.
*   **Spread:** 0px.
*   **Y-Offset:** 8px.
This mimics natural, diffused sunlight rather than a digital drop shadow.

### The "Ghost Border" Fallback
If contrast is insufficient (e.g., on ultra-bright screens), use a **Ghost Border**:
*   `outline_variant` at 15% opacity. This provides a structural hint without cluttering the canvas.

---

## 5. Components

### Buttons & Chips
*   **Primary Action:** Rounded `full` (9999px) using the `primary` to `primary_container` gradient. 
*   **Status Chips:** Use `error_container` for Urgent, `secondary_container` for In-Progress, and `tertiary_container` for Resolved. 
*   **Padding:** Ensure a minimum of `spacing.4` (1rem) horizontal padding for touch targets.

### Input Fields
*   **Style:** No bottom lines. Use `surface_container_high` as a filled background with a `DEFAULT` (0.5rem) corner radius.
*   **States:** On focus, transition the background to `surface_container_lowest` and add a `primary` Ghost Border (20% opacity).

### Cards & Lists
*   **Forbidden:** 1px horizontal dividers.
*   **Execution:** Use `spacing.6` (1.5rem) of vertical white space to separate list items. If items need distinct containment, use alternating background tones between `surface_container_low` and `surface_container_lowest`.

### Relevant Custom Components
*   **The "Pulse" Indicator:** A small, animated glowing dot using `primary` for active reports to show real-time "system life."
*   **Severity Slider:** A custom input using the spacing scale `spacing.px` for the track, with a `secondary` colored thumb to indicate the urgency of a report.

---

## 6. Do’s and Don’ts

### Do
*   **DO** use `xl` (1.5rem) rounded corners for large modal sheets to make the app feel "soft" and approachable.
*   **DO** use `surface_bright` to highlight the most important piece of information on a dense screen.
*   **DO** leave generous white space. If in doubt, increase spacing from `4` to `6`.

### Don't
*   **DON'T** use pure black `#000000`. Always use `on_surface` or `on_background` for text.
*   **DON'T** use 100% opaque borders. They create "visual cages" that make the app feel dated.
*   **DON'T** use high-saturation reds for everything. Use `error` sparingly for "Urgent" status only, otherwise, the user will feel overwhelmed.

---
*Document Version: 1.0.0 | Design Direction: Senior UI/UX Editorial Team*
---
name: Design System
colors:
  surface: '#11131c'
  surface-dim: '#11131c'
  surface-bright: '#373943'
  surface-container-lowest: '#0c0e17'
  surface-container-low: '#191b24'
  surface-container: '#1d1f29'
  surface-container-high: '#282933'
  surface-container-highest: '#33343e'
  on-surface: '#e2e1ef'
  on-surface-variant: '#c4c5d9'
  inverse-surface: '#e2e1ef'
  inverse-on-surface: '#2e303a'
  outline: '#8e90a2'
  outline-variant: '#434656'
  surface-tint: '#b8c3ff'
  primary: '#b8c3ff'
  on-primary: '#002388'
  primary-container: '#2e5bff'
  on-primary-container: '#efefff'
  inverse-primary: '#124af0'
  secondary: '#c4c5dd'
  on-secondary: '#2d2f42'
  secondary-container: '#46485c'
  on-secondary-container: '#b6b6cf'
  tertiary: '#b9c7e0'
  on-tertiary: '#233144'
  tertiary-container: '#606e84'
  on-tertiary-container: '#eaf0ff'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#dde1ff'
  primary-fixed-dim: '#b8c3ff'
  on-primary-fixed: '#001356'
  on-primary-fixed-variant: '#0035be'
  secondary-fixed: '#e0e0fa'
  secondary-fixed-dim: '#c4c5dd'
  on-secondary-fixed: '#181a2c'
  on-secondary-fixed-variant: '#444559'
  tertiary-fixed: '#d5e3fd'
  tertiary-fixed-dim: '#b9c7e0'
  on-tertiary-fixed: '#0d1c2f'
  on-tertiary-fixed-variant: '#3a485c'
  background: '#11131c'
  on-background: '#e2e1ef'
  surface-variant: '#33343e'
typography:
  display-xl:
    fontFamily: Inter
    fontSize: 48px
    fontWeight: '700'
    lineHeight: '1.1'
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '600'
    lineHeight: '1.2'
    letterSpacing: -0.01em
  headline-md:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: '1.3'
  body-lg:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '400'
    lineHeight: '1.6'
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: '1.5'
  body-sm:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: '1.5'
  label-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '600'
    lineHeight: '1'
    letterSpacing: 0.05em
  label-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '500'
    lineHeight: '1'
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  base: 4px
  xs: 8px
  sm: 12px
  md: 16px
  lg: 24px
  xl: 32px
  gutter: 24px
  margin: 48px
---

## Brand & Style

The design system is engineered for a high-performance **Tech-Modern** aesthetic, specifically tailored for the fast-paced event ticketing industry. It prioritizes clarity, speed, and a sense of "digital premium." The visual language balances the authority of a financial platform with the energy of a live entertainment service.

The style leverages **Minimalism** with a focus on functional aesthetics. By utilizing high-contrast surfaces and a deep, immersive base palette, the system ensures that critical information—such as ticket availability and pricing—remains the focal point. The interface should feel responsive, precise, and effortlessly professional, evoking trust in both event organizers and ticket buyers.

## Colors

This design system utilizes a dark-mode-first approach to create a sophisticated, high-tech atmosphere. The primary palette is built on **Deep Indigo** for deep backgrounds and **Slate** for secondary surfaces and structural elements.

The **Electric Blue** action color is reserved exclusively for primary interactions, ensuring a clear "click-path" for users. Status colors are vibrant and saturated to maintain high accessibility against the dark backgrounds. Contrast ratios must adhere to WCAG AA standards, particularly for secondary text and disabled states. Surfaces use subtle shifts in value to indicate hierarchy rather than heavy lines.

## Typography

The design system relies on **Inter** for its entire type scale. Inter provides the necessary utilitarian clarity required for data-heavy management screens while maintaining a modern, geometric feel for marketing-facing event pages.

Tighten letter-spacing on larger headlines to emphasize the "tech" character, while ensuring body copy remains at 0em spacing for maximum legibility. Use a semantic hierarchy: Bold weights for interactive labels and titles, and Regular weights for descriptive content. Labels and small metadata should utilize slightly increased tracking and medium-to-bold weights to remain legible against dark backgrounds.

## Layout & Spacing

The design system employs a **12-column fluid grid** with a fixed maximum width of 1440px for desktop views. The layout rhythm is based on a **4px baseline**, with most component spacing following 8px increments.

Generous whitespace is a core requirement to prevent the interface from feeling cluttered during high-traffic sales events. Vertical spacing between sections should be significant (32px+), while internal component padding should remain compact (16px–24px) to optimize information density in management dashboards.

## Elevation & Depth

Depth in this design system is achieved through **Tonal Layers** supplemented by **Ambient Shadows**. Instead of relying purely on black shadows, we use "Electric Blue" or "Indigo" tinted shadows at very low opacities (8-12%) to maintain color harmony.

- **Level 0 (Background):** Deep Indigo (#0F111A).
- **Level 1 (Cards/Tables):** Slate Indigo (#1A1C2E) with a subtle 1px border (#2D3748).
- **Level 2 (Dropdowns/Modals):** Lighter Slate (#24283B) with a soft, diffused shadow (Blur: 20px, Y: 10px).

Surfaces should appear to "float" slightly above the base layer, creating a clear distinction between the canvas and interactive objects.

## Shapes

The design system utilizes **Soft Rounded Corners** to humanize the technical aesthetic. The standard radius is **8px (0.5rem)** for small components like inputs and buttons, and **16px (1rem)** for larger containers like event cards and modal overlays.

This "Rounded" setting creates a approachable yet disciplined look. Avoid completely circular "pill" shapes except for status tags or specialized chips, as the 8-12px range better suits the structural integrity of data tables and complex forms.

## Components

### Buttons
- **Primary:** Solid Electric Blue background with White text. No gradients.
- **Secondary:** Ghost style with an Electric Blue border or Slate Indigo background.
- **State:** Hover states should lighten the background by 10%; active states should darken it.

### Event Cards
- Use a vertical stack for mobile and horizontal for desktop.
- Features a high-resolution image with an 8px radius, followed by title, date, and a "Buy Tickets" action pinned to the bottom.
- Background should be Level 1 Surface with a subtle hover elevation shift.

### Data Tables
- Use clean, borderless rows with subtle zebra-striping (#1A1C2E / #151724).
- Header row must be "Label-md" typography with a distinct bottom border.
- Interactive rows should highlight with an Electric Blue left-accent bar on hover.

### Form Fields
- Inputs use a Slate background with a 1px border. 
- **Focus State:** The border transitions to Electric Blue with a subtle 2px outer glow.
- Error states must include both a red border and a trailing icon for accessibility.

### Additional Components
- **Status Badges:** Small, high-contrast pills using the status color palette with 10% opacity backgrounds and 100% opacity text.
- **Progress Bars:** Thin 4px bars for checkout flows using the Electric Blue primary color.
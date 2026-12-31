---
name: Go-Link mobile workspace
description: Transparent liquid-glass camera control and photo workspace for the 友连 mobile experience.
colors:
  ink: "#141413"
  snow: "#FAF9F6"
  amber: "#FFB351"
  light-background: "#F1F0EC"
  light-surface: "#FAF9F6"
  light-surface-variant: "#E5E3DD"
  light-primary: "#934700"
  light-primary-container: "#FFE6C2"
  dark-background: "#101010"
  dark-surface: "#232322"
  dark-surface-variant: "#333331"
  dark-primary-container: "#49341E"
  dark-outline: "#93928E"
  dark-outline-variant: "#41413E"
typography:
  display:
    fontFamily: "System sans-serif"
    fontSize: "35sp"
    fontWeight: 700
    lineHeight: "42sp"
    letterSpacing: "-1sp"
  title:
    fontFamily: "System sans-serif"
    fontSize: "26sp"
    fontWeight: 700
    lineHeight: "32sp"
  body:
    fontFamily: "System sans-serif"
    fontSize: "14sp"
    fontWeight: 400
    lineHeight: "20sp"
  label:
    fontFamily: "System sans-serif"
    fontSize: "12sp"
    fontWeight: 600
    lineHeight: "16sp"
rounded:
  sm: "8dp"
  md: "12dp"
  lg: "16dp"
  panel: "20dp"
  glass: "24dp"
  sheet: "34dp"
spacing:
  xs: "4dp"
  sm: "8dp"
  md: "12dp"
  lg: "16dp"
  xl: "22dp"
  nav-bottom: "96dp"
components:
  glass-panel:
    backgroundColor: "{colors.light-surface}"
    textColor: "{colors.ink}"
    rounded: "{rounded.panel}"
    padding: "12dp"
  bottom-navigation:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.snow}"
    rounded: "{rounded.glass}"
    height: "54dp"
  segmented-choice:
    backgroundColor: "{colors.light-surface}"
    textColor: "{colors.ink}"
    rounded: "{rounded.lg}"
    height: "48dp"
  shutter-control:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.snow}"
    rounded: "18dp"
    size: "72dp x 58dp"
  album-grid:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.snow}"
    rounded: "{rounded.sm}"
    padding: "5dp gap"
  bottom-sheet:
    backgroundColor: "{colors.light-surface}"
    textColor: "{colors.ink}"
    rounded: "{rounded.sheet}"
    padding: "18dp 22dp 24dp"
---
# Design System: Go-Link mobile workspace

## Overview
**Creative North Star: "Liquid Glass Field Kit"**

This cross-platform world uses a transparent liquid-glass workspace that stays attached to the camera image, photo content, and desktop work area. The interface is quiet, tactile, and operational. Glass surfaces create separation through translucency, rim light, and tonal contrast while the underlying image remains the primary material.

The system uses neutral black and warm off-white as its structural voice. Amber is reserved for active camera states, selected values, focus marks, and the shutter's ready or running state. Motion is continuous and explanatory, using short fades, slides, crossfades, and spring settling for navigation and state changes.

**Key Characteristics:**
- Content-first camera monitor and photo grid.
- Transparent or translucent panels with thin highlight edges.
- Compact rounded rectangles for controls, with circles reserved for status marks and selection affordances.
- All buttons use circular or capsule silhouettes. Selection uses a filled translucent state instead of outline-only treatment.
- Amber as a state signal rather than a decorative accent.
- Glass tint adapts to the surrounding surface. Light backgrounds receive stronger top highlights, dark and photographic backgrounds receive a controlled surface tint.

## Colors
The palette is a warm neutral field with a single amber signal color, tuned for readable controls over photographs in both light and dark modes.

### Primary
- **Amber** (#FFB351): Active state, selected values, focus reticle, progress emphasis, and shutter-ready detail.
- **Light Primary** (#934700): Material primary role for light-mode actions and text-on-light surfaces.
- **Dark Primary Container** (#49341E): Warm dark container for selected or emphasized content in dark mode.

### Neutral
- **Ink** (#141413): Dark control surfaces, monitor backdrop, scrims, and dark-mode text-on-light contrast.
- **Snow** (#FAF9F6): Light surface, light text on dark controls, and rim highlight source.
- **Light Background** (#F1F0EC): Light-mode workspace background.
- **Light Surface Variant** (#E5E3DD): Light-mode tonal separation and inactive control surfaces.
- **Dark Background** (#101010): Dark-mode workspace background.
- **Dark Surface** (#232322): Dark-mode panels.
- **Dark Surface Variant** (#333331): Dark-mode inactive surfaces and selected rail surfaces.

### Named Rules
**The Amber Signal Rule.** Amber marks an active or changing camera state. It does not become a general decoration or a full-screen wash.

**The Image First Rule.** Neutral glass and dark overlays must preserve the photo or viewfinder as the first visual read.

## Typography
System sans-serif is used throughout. The type is compact and legible for a camera-side working context, with bold display text reserved for the connected camera identity and high-salience sheet titles.

### Hierarchy
- **Display** (700, 35sp, 42sp line-height, -1sp tracking): Connected camera model in the expanded header.
- **Title** (700, 26sp): Sheet and pairing headings.
- **Body** (400, 14sp, approximately 20sp line-height): Settings rows, explanatory copy, and controls.
- **Label** (600, 12sp, 16sp line-height): Parameter names, navigation labels, and compact metadata.
- **Micro metadata** (600, 11sp, 18sp line-height): RAW, video, and small photo badges.

## Layout
Mobile content is edge-aware and leaves at least 34dp for the system gesture area. The bottom navigation reserves 96dp plus the system inset when visible. Primary pages use 10–16dp horizontal content margins, 12dp panel padding, and 12dp vertical grouping. Album grids use 3 fixed columns on narrow screens with 5dp gaps, and adaptive 166dp columns with 9dp gaps on wider screens. Settings groups are capped at 680dp and use 16dp outer insets. The capture page changes from a stacked monitor-and-controls layout to a 316dp control rail at 690dp and above.

The mobile navigation is a centered glass capsule at up to 330dp wide and 91% of the available width. The capsule sits 14dp above the system inset. Fullscreen capture removes the navigation reservation and lets the monitor reach the edges.

## Elevation & Depth
Depth is primarily tonal and translucent. Acrylic panels use a vertical surface gradient from approximately 78% to 48% surface alpha and a 1dp vertical rim border. Haze glass uses a 24dp shape, a dark translucent fallback, a dark tint, and a thin rim highlight. There are no broad drop shadows in the shared mobile system.

**Shadow Vocabulary.** No reusable drop-shadow token is present. Separation comes from blur, alpha, borders, scrims, and the dark monitor backdrop.

**The Rim Light Rule.** A glass edge is a thin highlight that clarifies the boundary without turning the panel into a raised card.

**The Background Tint Rule.** Glass components derive a restrained tint from the current environment. Light surfaces increase the top highlight, dark surfaces increase the luminous fill, and image surfaces limit saturation so the content remains primary.

**The Motion Rule.** Rapid horizontal movement keeps the current glass color stable. After movement settles, the tint and selected state ease into their destination color.

## Shapes
The shape language is rounded rectangular and deliberately compact. Shared panels use 20dp corners, haze navigation uses 24dp, segmented controls use 16dp outer and 13dp inner corners, and bottom sheets use 34dp top corners. Small photo tiles use 8dp on narrow grids and 13dp on wider grids. Circles are used for navigation status dots, selection checks, and focused status indicators. Borders are generally 1dp and low-alpha, with 2dp amber selection borders on selected photos.

## Components
**Glass panel.** Acrylic surfaces group settings, capture controls, and desktop rails. They use a translucent vertical gradient, a 1dp low-alpha rim border, 20dp corners, and 12dp internal padding. The panel stays visually subordinate to the content beneath it.

**Bottom navigation.** A Haze glass capsule carries three workspaces. It is 24dp rounded, 6dp inset around a 54dp active cell, and uses a moving translucent highlight with a 1dp rim. Active mobile icons use amber, while inactive icons remain snow-toned for contrast over the glass.

**Segmented choice.** A compact horizontal choice control uses a 16dp outer shape, 3dp internal padding, 48dp minimum height, and a 13dp active segment shape. Active text uses the on-surface color and a short 18dp by 2dp amber marker.

**Camera header.** The expanded header presents the camera model in 35sp bold text with battery and connection glyphs. In compact capture mode it collapses into a 48dp rounded camera tile with a 5dp amber status dot.

**Capture monitor and shutter.** The monitor is an ink-backed image surface with optional thirds grid, amber focus reticle, zoom gestures, and low-alpha dark status overlays. The shutter is a 72dp by 58dp precision control with an 18dp outer corner, 48dp by 34dp gradient face, radial tick marks, and a spring-compressed running state.

**Album grid.** Photo tiles preserve the image as the dominant layer. Selected tiles shrink to 92%, receive a 2dp amber outline and dark wash, and show a compact circular check affordance. Media badges use ink overlays with 5dp corners.

**Settings group.** Settings are grouped under 14sp semibold labels and contained in acrylic panels. Rows are at least 58dp high with 18dp horizontal padding and low-alpha dividers. Switches use amber tracks and ink thumbs when checked.

**Bottom sheet.** Sheets use 34dp top corners, a 0.48-alpha ink scrim, 22dp horizontal padding, 12dp vertical rhythm, and a maximum width of 500dp.

**Glass control.** Shared buttons and compact tabs use a 36dp capsule inside a 48dp interaction target. Their surface, highlight, and selected tint adapt to the background context. No hard shadow is used.

**Tab capsule.** A wide capsule groups an icon and label for a primary tool. A related secondary action may sit beside it in an independent circular glass control.

## Do's and Don'ts
### Do:
- **Do** keep the viewfinder or photo grid as the first visual read.
- **Do** use amber only for active states, selected values, focus, progress, and the primary capture signal.
- **Do** preserve 48dp or larger interactive heights and the 34dp mobile system-bottom reserve.
- **Do** use translucent tonal layering and 1dp rim borders to define glass surfaces.
- **Do** add a visible top highlight on light backgrounds and a luminous fill on dark or photographic backgrounds.
- **Do** use short fades and slides for workspace changes, with spring settling for the moving navigation selection and shutter compression.

### Don't:
- **Don't** turn every action into a large circular floating button. The shipped controls use compact rounded rectangles, with circles reserved for status and selection details.
- **Don't** place opaque panels over the core image when a translucent surface or dark overlay is sufficient.
- **Don't** use bottom shadows to fake glass depth.
- **Don't** combine outline-only navigation items with filled capsule containers.
- **Don't** introduce a second accent color for routine controls.
- **Don't** add broad hard-offset shadows to the liquid-glass surfaces.
- **Don't** canonize the legacy mobile visual world. This document records the replacement liquid-glass system shipped in the current implementation.

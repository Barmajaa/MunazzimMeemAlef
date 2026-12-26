# Design System

## 1. Overview

This document defines the visual identity, design principles, UI components, typography, spacing, icons, and interface
guidelines used throughout the application.

The application follows **Material Design 3** principles with a consistent, modern, minimal, and professional visual
language.

### 1.1 Design Principles

- **Consistency:** Maintain consistent visual patterns across all screens.
- **Simplicity:** Keep interfaces clean and easy to understand.
- **Clarity:** Prioritize readability and clear visual hierarchy.
- **Accessibility:** Ensure sufficient contrast and accessible interactions.
- **Responsiveness:** Support different desktop window sizes.
- **Productivity:** Minimize unnecessary interactions and distractions.
- **Maintainability:** Use reusable components and centralized design tokens.

### 1.2 Design Direction

- Design Style: Modern, Minimal, Professional.
- Design System: Material Design 3.
- Primary Platform: Desktop (Windows and Linux).
- UI Framework: Compose Multiplatform.
- Layout Direction: Support both LTR and RTL where applicable.
- Theme Support: Light and Dark.

---

## 2. Color Palette

### 2.1 Primary Colors

- Primary: #5B91A3
- Primary Dark: #416F80
- Primary Light: #A8C5D0
- Primary Container: #DCEAF0

### 2.2 Background Colors

- Main Background: #F4F7F8
- Surface: #FFFFFF
- Surface Variant: #E8EFF2
- Sidebar Background: #EAF1F4

### 2.3 Text Colors

- Primary Text: #263238
- Secondary Text: #60747D
- White Text: #FFFFFF
- Disabled Text: #9EADB3

### 2.4 Accent Colors

- Accent: #D49B55
- Accent Light: #F4E8D5
- Highlight: #E7B86A

### 2.5 Semantic Colors

- Success: #4D956F
- Warning: #D49B55
- Error: #C75B5B
- Info: #568BB5

### 2.6 Borders & Dividers

- Border: #D7E1E5
- Divider: #E5ECEF
- Focus Border: #5B91A3

### 2.7 Dark Theme

- Main Background: #172126
- Surface: #202D33
- Surface Variant: #2B3B43
- Primary: #80B2C3
- Primary Text: #F1F5F6
- Secondary Text: #B0BEC5
- Accent: #E5B66F
- Border: #3A4B53

### 2.8 Color Usage Guidelines

- Use Primary for primary actions and important interactive elements.
- Use Primary Dark for buttons requiring white text in the light theme.
- Use Main Background for the main application background.
- Use Surface for cards, dialogs, and elevated content.
- Use Surface Variant for secondary containers and grouped elements.
- Use Primary Text for headings and important content.
- Use Secondary Text for descriptions and supporting information.
- Use Accent for highlights, decorative elements, and selected emphasis.
- Use Semantic Colors to communicate status and feedback.
- Use Borders and Dividers sparingly.

### 2.9 Contrast Guidelines

- Maintain a minimum contrast ratio of 4.5:1 for normal text.
- Maintain a minimum contrast ratio of 3:1 for large text and meaningful UI elements.
- Avoid using Accent colors for small text on light backgrounds.
- Use dark text on the Primary color when necessary.
- Use appropriate foreground colors for every background.

---

## 3. Typography

### 3.1 Font Families

- Arabic and interface text: Thmanyah Sans.
- Main headings and display text: Thmanyah Serif Display.
- Long-form and body text: Thmanyah Serif Text.
- Use only Thmanyah Light, Regular, Medium, Bold, and Black weights. Do not introduce platform, system, or third-party font families.
- Use Eastern Arabic digits (`٠`–`٩`) in Arabic and Western digits (`0`–`9`) in English. Input fields and previously saved user content normalize digits according to the active language.

### 3.2 Font Weights

- Light: 300
- Regular: 400
- Medium: 500
- Bold: 700
- Black: 900

Thmanyah's email response (ticket `539417`) permits app use subject to the [published online font license](https://font.thmanyah.com/licenses); no separate license attachment is required. The applicable version and repository-administrator review have not been established. The UI packages the 15 Thmanyah OTF resources. Do not distribute or imply Thmanyah's endorsement or affiliation until the internal compliance review is complete.

### 3.3 Typography Scale

| Style           | Size | Weight   | Usage                      |
|-----------------|-----:|----------|----------------------------|
| Display Large   | 36sp | Bold     | Major application headings |
| Display Medium  | 32sp | Bold     | Large page titles          |
| Headline Large  | 28sp | SemiBold | Screen headings            |
| Headline Medium | 24sp | SemiBold | Section headings           |
| Headline Small  | 20sp | SemiBold | Card headings              |
| Title Large     | 18sp | SemiBold | Important titles           |
| Title Medium    | 16sp | Medium   | Component titles           |
| Title Small     | 14sp | Medium   | Small headings             |
| Body Large      | 16sp | Regular  | Main content               |
| Body Medium     | 14sp | Regular  | Standard text              |
| Body Small      | 12sp | Regular  | Supporting text            |
| Label Large     | 14sp | Medium   | Buttons                    |
| Label Medium    | 12sp | Medium   | Form labels                |
| Label Small     | 11sp | Medium   | Compact labels             |

### 3.4 Typography Guidelines

- Use consistent typography throughout the application.
- Maintain a clear hierarchy between headings and body text.
- Use SemiBold for important headings.
- Avoid excessive font weights.
- Ensure Arabic text renders correctly.
- Support Arabic diacritics without clipping.
- Allow sufficient line height for Arabic typography.
- Avoid unnecessarily small text.
- Use tabular numbers where numerical alignment is important.

---

## 4. Spacing

### 4.1 Spacing System

The application follows a 4dp spacing scale.

| Token | Value |
|-------|------:|
| XXS   |   2dp |
| XS    |   4dp |
| SM    |   8dp |
| MD    |  12dp |
| LG    |  16dp |
| XL    |  24dp |
| XXL   |  32dp |
| XXXL  |  48dp |
| Huge  |  64dp |

### 4.2 Spacing Guidelines

- Use consistent spacing between related elements.
- Use smaller spacing within grouped components.
- Use larger spacing between independent sections.
- Maintain consistent page padding.
- Avoid unnecessary empty space.
- Apply the spacing scale instead of arbitrary values.

### 4.3 Layout Dimensions

- Window Default Size: 1280dp × 800dp.
- Window Minimum Size: 640dp × 480dp.
- Window Title Bar Height: 40dp.
- Window Control Button Width: 44dp.
- Window Corner Radius (floating): 12dp.
- Window Icon Size: 22dp.
- Sidebar Width: 240dp.
- Collapsed Sidebar Width: 72dp.
- Top Bar Height: 64dp.
- Minimum Button Height: 40dp.
- Standard Button Height: 44dp.
- Input Height: 44dp.
- Standard Icon Size: 24dp.
- Small Icon Size: 18dp.
- Large Icon Size: 32dp.

---

## 5. Components

All UI components should be reusable, consistent, and follow Material Design 3 principles.

### 5.1 Buttons

Types:

- Primary Button.
- Secondary Button.
- Outlined Button.
- Text Button.
- Icon Button.
- Floating Action Button.

Guidelines:

- Use Primary Button for the main action.
- Use Secondary and Outlined Buttons for alternative actions.
- Use Text Buttons for low-priority actions.
- Use Icon Buttons for icon-only interactions.
- Provide clear visual feedback.
- Include appropriate disabled states.

### 5.2 Input Fields

Components:

- Text Field.
- Search Field.
- Password Field.
- Dropdown Field.
- Multiline Text Field.

Guidelines:

- Provide clear labels and placeholders.
- Display validation messages when necessary.
- Show focus and error states.
- Maintain consistent input dimensions.
- Support keyboard navigation.

### 5.3 Cards

Components:

- Task Card.
- Job Card.
- Idea Card.
- Information Card.
- Statistics Card.

Guidelines:

- Use Surface as the default background.
- Maintain consistent padding.
- Use subtle borders.
- Keep card content organized.
- Avoid unnecessary visual decoration.

### 5.4 Lists

Components:

- Ideas List.
- Jobs List.
- Tasks List.
- Navigation List.

Guidelines:

- Maintain consistent item spacing.
- Use clear item hierarchy.
- Support empty states.
- Provide appropriate selection and hover states.
- Use dividers only when necessary.

### 5.5 Dialogs

Types:

- Confirmation Dialog.
- Alert Dialog.
- Form Dialog.
- Information Dialog.

Guidelines:

- Use dialogs for important decisions and focused interactions.
- Provide clear titles and descriptions.
- Keep actions concise.
- Distinguish primary and secondary actions.
- Allow dismissal when appropriate.

### 5.6 Navigation

Components:

- Navigation Sidebar.
- Navigation Item.
- Top App Bar.
- Breadcrumbs (when necessary).

Guidelines:

- Place the navigation sidebar on the right side.
- Display navigation icons alongside their labels.
- Highlight the currently selected destination.
- Maintain consistent navigation item dimensions.
- Support sidebar collapsing and expanding.
- Keep the main content area on the left side.

### 5.7 Feedback Components

Components:

- Snackbar.
- Toast.
- Progress Indicator.
- Loading Indicator.
- Empty State.
- Error State.
- Success Message.

Guidelines:

- Use appropriate semantic colors.
- Provide meaningful feedback after user actions.
- Avoid unnecessary interruptions.
- Display loading indicators for operations that take noticeable time.

### 5.8 Menus

Components:

- Dropdown Menu.
- Context Menu.
- Overflow Menu.

Guidelines:

- Use menus for secondary actions.
- Keep menu items concise.
- Include icons when they improve recognition.
- Ensure menus are positioned correctly within the available window.

---

## 6. Icons

### 6.1 Icon System

- Icon Library: Material Icons.
- Preferred Style: Rounded.
- Standard Size: 24dp.
- Small Size: 18dp.
- Large Size: 32dp.

### 6.2 Icon Guidelines

- Use consistent icon styles.
- Prefer recognizable and familiar icons.
- Avoid mixing different icon libraries unnecessarily.
- Use tooltips for icons without visible labels.
- Maintain consistent alignment and dimensions.
- Use semantic colors only when appropriate.

### 6.3 Application Icons

| Purpose       | Icon          |
|---------------|---------------|
| Menu          | MoreVert      |
| Navigation    | Menu          |
| Search        | Search        |
| Ideas         | Lightbulb     |
| Jobs          | Work          |
| Tasks         | TaskAlt       |
| Add           | Add           |
| Edit          | Edit          |
| Delete        | Delete        |
| Settings      | Settings      |
| Notifications | Notifications |
| Calendar      | CalendarMonth |
| Filter        | FilterList    |
| Sort          | Sort          |
| Close         | Close         |
| Back          | ArrowBack     |
| Forward       | ArrowForward  |
| More Options  | MoreHoriz     |
| Expand        | ExpandMore    |
| Collapse      | ExpandLess    |
| Home          | Home          |

---

## 7. UI Guidelines

### 7.1 General Layout

- Use a consistent application layout.
- Keep the navigation sidebar on the right.
- Keep the main content area on the left.
- Maintain consistent alignment.
- Use a clear visual hierarchy.
- Avoid overcrowded screens.

### 7.2 Window Management

- Use a custom undecorated window frame matching the application's Light and Dark themes, color palette, borders, and Thmanyah typography instead of the default OS title bar.
- Render a themed 40dp title bar displaying the application icon, localized application name, active section title, and Minimize / Maximize-or-Restore / Close caption controls mirrored for RTL (Arabic) and LTR (English) layouts.
- Use rounded outer corners (12dp) and a subtle 1dp border when floating on platforms that support per-pixel translucency, falling back gracefully to square corners when translucency is unavailable. Use flush square edges with no outer border when maximized.
- Dim title bar content and soften the outer border when the window is inactive, and tint the Close control with the semantic error color on hover/press.
- Support title-bar dragging, double-click maximize/restore, drag-to-unmaximize from maximized state, 8-way edge/corner resizing, centered startup, minimum window size (640dp × 480dp), and taskbar-aware maximized bounds.
- Support window resizing.
- Support maximized and restored window states.
- Adapt content to available window dimensions.
- Avoid fixed dimensions for large content areas.
- Prevent unnecessary horizontal scrolling.
- Maintain usable layouts at smaller window sizes.

### 7.3 Navigation Guidelines

- Keep navigation consistent across screens.
- Highlight the active navigation item.
- Preserve navigation context when switching screens.
- Use clear labels and recognizable icons.

### 7.4 Interaction Guidelines

- Provide visual feedback for interactive elements.
- Support mouse and keyboard interactions.
- Use hover, focus, pressed, and disabled states.
- Prevent accidental destructive actions.
- Provide confirmation for irreversible operations when appropriate.

### 7.5 Empty States

- Display a meaningful message when no data exists.
- Explain why the section is empty when useful.
- Provide a relevant action when possible.
- Avoid leaving blank screens without explanation.

### 7.6 Error Handling

- Display clear and understandable error messages.
- Explain how users can resolve common errors.
- Avoid exposing technical details unnecessarily.
- Preserve user input whenever possible.

### 7.7 Forms and Validation

- Use clear field labels.
- Validate input appropriately.
- Display validation feedback near the relevant field.
- Distinguish required and optional fields.
- Prevent invalid submissions when necessary.

---

## 8. Themes

### 8.1 Light Theme

- Use light backgrounds.
- Use dark text for readability.
- Use subtle borders and dividers.
- Use primary colors for important actions.
- Maintain sufficient contrast.

### 8.2 Dark Theme

- Use dark backgrounds and surfaces.
- Use light text for readability.
- Use adjusted primary and accent colors.
- Avoid pure black as the default background.
- Maintain sufficient contrast.
- Preserve the same visual hierarchy as the Light Theme.

### 8.3 Theme Switching

- Support Light, Dark, and System Default modes.
- Apply theme changes consistently across all screens.
- Avoid inconsistent colors between components.

---

## 9. States

All interactive components should support appropriate UI states.

### 9.1 Component States

- Default.
- Hovered.
- Focused.
- Pressed.
- Selected.
- Disabled.
- Loading.
- Error.
- Success.

### 9.2 State Guidelines

- Ensure states are visually distinguishable.
- Maintain consistent behavior across similar components.
- Do not rely on color alone to communicate important states.
- Provide accessible feedback for keyboard and mouse interactions.

---

## 10. Motion and Animations

### 10.1 Motion Principles

- Keep animations subtle and purposeful.
- Avoid unnecessary motion.
- Maintain consistent animation behavior.
- Use motion to communicate state changes.

### 10.2 Animation Guidelines

- Use short transitions for hover and focus states.
- Use smooth transitions for navigation.
- Keep selection and layout transitions between 140 ms and 200 ms; use a subtle fade with a small vertical offset for screen changes.
- Show a visible, draggable scrollbar whenever a region has vertical or horizontal overflow; provide at least a 24 dp interaction target, with a slim rounded thumb using theme-aware idle and hover colors.
- Avoid excessive animations.
- Respect reduced-motion preferences where supported.

---

## 11. Accessibility

- Maintain sufficient color contrast.
- Support keyboard navigation.
- Provide visible focus indicators.
- Use meaningful labels for interactive elements.
- Provide tooltips for icon-only controls.
- Avoid communicating information through color alone.
- Support readable text scaling where practical.
- Ensure Arabic and English text are readable.
- Prevent text clipping and overlapping.
- Provide appropriate accessibility descriptions for icons and controls.

---

## 12. Design Assets

### 12.1 Asset Categories

- Application Icon.
- Application Logo.
- Brand Assets.
- Illustrations.
- UI Icons.
- Screenshots.
- Design References.

### 12.2 Asset Guidelines

- Use consistent naming conventions.
- Store assets in organized directories.
- Prefer vector formats for scalable graphics.
- Optimize raster images.
- Avoid duplicate assets.
- Keep original source files when available.

---

## 13. Design Implementation

### 13.1 Design Tokens

- Centralize colors, typography, spacing, and dimensions.
- Avoid hardcoded design values throughout UI components.
- Use semantic names for design tokens.
- Keep Light and Dark theme definitions separate.
- Ensure all reusable components consume the shared design tokens.

### 13.2 Component Architecture

- Build reusable UI components.
- Separate UI components from business logic.
- Maintain consistent component APIs.
- Avoid duplicating UI implementations.
- Keep component responsibilities focused.

### 13.3 Naming Conventions

- Use descriptive names for design tokens.
- Use PascalCase for composable component names.
- Use camelCase for properties and functions.
- Use semantic names rather than arbitrary color names.
- Keep naming consistent across the project.

---

## 14. Design Review

Before considering a screen or component complete, verify the following:

- [ ] Follows the Design System.
- [ ] Uses the approved Color Palette.
- [ ] Uses the defined Typography Scale.
- [ ] Follows the Spacing System.
- [ ] Uses consistent components and icons.
- [ ] Supports Light and Dark Themes.
- [ ] Supports appropriate interaction states.
- [ ] Provides accessible contrast.
- [ ] Supports keyboard navigation.
- [ ] Handles empty and error states.
- [ ] Adapts to different window sizes.
- [ ] Supports Arabic and English text correctly.

---

## 15. Maintenance

- Update this document whenever design decisions change.
- Keep implementation consistent with documented specifications.
- Review existing components before introducing new ones.
- Document significant design changes.
- Avoid introducing conflicting visual patterns.
- Keep design assets and implementation synchronized.
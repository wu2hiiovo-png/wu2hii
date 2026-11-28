# VPN Client — Visual Design System

This is the visual specification for the dedicated VPN client module. It is intentionally separate from the existing CleanX Toolbox UI.

## Product direction

A calm, premium network-security product: midnight navy surfaces, a restrained aurora gradient, high-contrast typography, generous spacing, and purposeful motion. The UI should feel polished and confident rather than gamer-like or overloaded with neon.

## Color tokens

| Token | Value | Use |
|---|---:|---|
| Background | `#080D18` | App canvas |
| Surface | `#101A2B` | Main cards |
| Surface raised | `#17243A` | Node rows / sheets |
| Primary | `#7C9CFF` | Main action and active states |
| Secondary | `#65E6D1` | Secure / healthy indicators |
| Text | `#F3F6FF` | Primary copy |
| Muted | `#8E9DB8` | Secondary copy |
| Warning | `#FFBE6B` | Attention state |
| Error | `#FF718B` | Failure state |

## Home screen

1. Top bar: compact brand mark, app name, privacy status chip.
2. Hero: large connection orb with layered radial gradients and a subtle rotating halo only while connecting. The orb is a real button with accessible label and clear states.
3. State copy: disconnected / preparing / connecting / connected / reconnecting / failed. Never show “connected” until the tunnel backend confirms it.
4. Connected summary: selected exit location, measured latency, session duration, and session traffic. Hide or label unavailable values rather than fabricating them.
5. Quick status card: global route, DNS protection, and leak protection state.
6. Bottom navigation: Home, Locations, Settings.

## Locations

- Search field with clear affordance.
- Group by region; each node row shows a user-defined label, protocol badge, and measured latency.
- Selection uses a clear checkmark and selected surface.
- Latency test has idle, running, success, and failure states.
- Never display a country flag as the only region identifier.

## Settings

- Global routing is the default and clearly described.
- DNS behavior and IPv6 handling are explicit.
- Per-app bypass is opt-in and visibly changes the routing mode.
- Android Always-on VPN / Block connections without VPN guidance is available for system lockdown.
- No analytics, ad SDK, or account requirement in the privacy-first baseline.

## Motion

- 180–260 ms for card and navigation transitions.
- 500–900 ms gentle connection transition; avoid infinite motion when idle.
- Press feedback: scale to 0.98, restore with a soft spring.
- Respect Android animator duration scale and reduce-motion preferences.
- All motion must preserve state clarity and accessibility.

## Accessibility and responsive layout

- Minimum 48 dp touch targets.
- Text scales with system font settings.
- Contrast target: WCAG AA for text and controls.
- Content remains usable on narrow phones and landscape layouts.
- Use semantic labels for the connection control and node selection.

## Implementation gate

Visual states are presentation only. The connected state must be driven by the VPN service and core callbacks; no UI-only timer may simulate a successful tunnel. The design is not a release claim until the core, routing, DNS, IPv6, network handover, and leak tests pass.

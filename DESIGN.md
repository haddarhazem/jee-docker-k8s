---
name: Gestion des étudiants
description: A Kubernetes teaching dashboard drawn as a hand-hung stadium scoreboard, readable from the back of a lit classroom.
colors:
  ardoise: "#22303a"
  ardoise-fonce: "#18232b"
  ardoise-clair: "#33444f"
  craie: "#d5dde2"
  plaque: "#fbfbf8"
  encre: "#141414"
  encre-douce: "#46525b"
  fond: "#e7eae8"
  trait: "#c9cfcc"
  jaune: "#f5c400"
  jaune-presse: "#dcae00"
  v1: "#2563eb"
  v2: "#15803d"
  echec: "#d92d20"
typography:
  display:
    fontFamily: "Barlow Condensed, Arial Narrow, sans-serif"
    fontSize: "var(--taille-score, 4rem)"
    fontWeight: 700
    lineHeight: 1
    letterSpacing: "-0.01em"
    fontFeature: "tnum"
  headline:
    fontFamily: "Barlow Condensed, Arial Narrow, sans-serif"
    fontSize: "2.6rem"
    fontWeight: 700
    lineHeight: 1
    fontFeature: "tnum"
  title:
    fontFamily: "Barlow Condensed, Arial Narrow, sans-serif"
    fontSize: "1.15rem"
    fontWeight: 700
    lineHeight: 1.15
  body:
    fontFamily: "Barlow, Segoe UI, sans-serif"
    fontSize: "1rem"
    fontWeight: 400
    lineHeight: 1.4
  label:
    fontFamily: "Barlow, Segoe UI, sans-serif"
    fontSize: "0.8rem"
    fontWeight: 600
    lineHeight: 1.1
    letterSpacing: "0.1em"
  code:
    fontFamily: "Consolas, Cascadia Mono, ui-monospace, monospace"
    fontSize: "0.78rem"
    fontWeight: 400
rounded:
  none: "0px"
  field: "3px"
  control: "4px"
  pill: "1rem"
spacing:
  hair: "2px"
  xs: "0.45rem"
  sm: "0.7rem"
  md: "0.9rem"
  lg: "1.1rem"
  xl: "1.6rem"
components:
  button-demo:
    backgroundColor: "{colors.jaune}"
    textColor: "{colors.encre}"
    typography: "{typography.body}"
    rounded: "{rounded.control}"
    padding: "0.7rem 0.9rem"
    width: "100%"
  button-demo-hover:
    backgroundColor: "#ffd21a"
  button-demo-active:
    backgroundColor: "{colors.jaune-presse}"
  button-demo-disabled:
    backgroundColor: "{colors.trait}"
    textColor: "{colors.encre-douce}"
  tab:
    backgroundColor: "{colors.ardoise}"
    textColor: "{colors.craie}"
    rounded: "{rounded.control}"
    padding: "0.55rem 1rem"
  tab-hover:
    backgroundColor: "{colors.ardoise-clair}"
    textColor: "{colors.plaque}"
  tab-current:
    backgroundColor: "{colors.plaque}"
    textColor: "{colors.ardoise}"
  plate:
    backgroundColor: "{colors.plaque}"
    textColor: "{colors.encre}"
    rounded: "{rounded.none}"
    padding: "1rem 0.9rem 0.6rem"
  node-column:
    backgroundColor: "{colors.ardoise}"
    textColor: "{colors.plaque}"
    rounded: "{rounded.none}"
    padding: "0.8rem"
  panel:
    backgroundColor: "{colors.plaque}"
    textColor: "{colors.encre}"
    rounded: "{rounded.none}"
    padding: "0.8rem 0.9rem"
  input-text:
    backgroundColor: "#ffffff"
    textColor: "{colors.encre}"
    typography: "{typography.body}"
    rounded: "{rounded.field}"
    padding: "0.6rem 0.7rem"
  command-strip:
    backgroundColor: "{colors.ardoise}"
    textColor: "{colors.plaque}"
    typography: "{typography.code}"
    rounded: "{rounded.none}"
    padding: "0.55rem 0.7rem"
---

# Design System: Gestion des étudiants

## Overview

**Creative North Star: "The Hand-Hung Scoreboard"**

The cluster is a stadium scoreboard: a painted slate frame holds white enamel plates, and every pod is a team plate whose tally of served requests is readable from the back row. The slate owns the header and the node columns; the plates carry the numbers; colour is reserved for data and for the things you can press. Nothing glows, nothing is bevelled, there are no stadium lights. The board is flat paint and enamel, and it changes only because the cluster changed.

Density is set for projection, not for a desk. The whole dashboard lives in one viewport at 1440x900 and 1920x1080 with no scrolling, and the root type size follows the viewport width so the same board reads the same in either projector resolution. Numbers are the heroes: condensed, tabular, black on white, and as large as the smallest plate allows. Text is Barlow, quiet and sturdy. The interface copy is French.

The world refuses the dark navy KPI-tile dashboard with status dots. State is never a dot; it is the plate itself changing material (dashed outline, moving hatch, white enamel, greyed and struck, red band).

**Key Characteristics:**
- Slate frame, white enamel plates, black condensed tabular numerals.
- Colour is a data channel: blue is v1, green is v2, red is failure, and nothing else.
- Yellow appears only on what can be pressed.
- Flat surfaces; the only surface shadow is the momentary lift on a plate that just served a request.
- One shared tally size across all pod plates, so equal scores read equal.
- One projected viewport, scaled from the viewport width.

## Colors

A cool slate-and-enamel neutral field with three working signal colours and one action colour.

### Primary
- **Scoreboard Yellow** (jaune): the action colour. Demo buttons, the replica stepper, the primary "Ajouter un étudiant" button, the checked traffic switch. Pressed state is **Pressed Yellow** (jaune-presse).

### Secondary
- **Version One Blue** (v1): every trace of image `jee-app:1.0`: the plate version band, v1 bars in the request barcode, the legend swatch.
- **Version Two Green** (v2): every trace of `jee-app:2.0`, in exactly the places blue occupies for v1. The rolling update is read as blue plates and blue bars turning green.

### Tertiary
- **Failure Red** (echec): failed requests and failed states only: failed plate band and state line, failed bars in the barcode, the failure counter flipping to red, warning events, a kubectl command that errored, form validation errors.

### Neutral
- **Painted Slate** (ardoise): the frame. Header, node columns, the failure counter at rest, table header row, the kubectl command strip, the 2px outline and connectors of the request path.
- **Deep Slate** (ardoise-fonce): the persistent-volume strip under the database plate and the darker stripe of a NotReady node column.
- **Lit Slate** (ardoise-clair): tab hover, the volume strip's top rule, dashed empty-state outlines, scrollbar thumb.
- **Chalk** (craie): secondary text on slate (9:1), the dashed outline of pending plates.
- **Enamel White** (plaque): plates, panels, table body, form card; also primary text on slate.
- **Ink** (encre): primary text on light surfaces, tally numerals, the database plate's band, focus outline.
- **Soft Ink** (encre-douce): secondary text on light surfaces (7.9:1), state lines, timestamps.
- **Wall** (fond): page background behind plates and panels; the replica count well.
- **Rule** (trait): hairline dividers, input borders, idle bars in the barcode, the switch track, disabled buttons.

### Named Rules
**The Pressable Yellow Rule.** Yellow (jaune) appears only on a control that does something when pressed. If it cannot be clicked, it is not yellow.

**The Version Channel Rule.** Blue means v1 and green means v2, everywhere, with no other meaning. Never use either for decoration, links, or "success".

**The Honest Red Rule.** Red (echec) is reserved for failure. A zero failure count is only convincing because red would show if a request failed.

## Typography

**Display Font:** Barlow Condensed (with Arial Narrow, sans-serif), self-hosted at 600 and 700
**Body Font:** Barlow (with Segoe UI, sans-serif), self-hosted at 400, 500 and 600
**Label/Mono Font:** Consolas (with Cascadia Mono, ui-monospace) for kubectl commands only

**Character:** A stadium numeral face beside a plain workshop sans: the condensed figures carry every number and name worth reading from the back of the room, Barlow carries everything said about them.

The root size is fluid (`font-size: clamp(14px, 1.04vw, 21px)`) and every size below is in rem, so the board scales as one piece. Under 1000px the root is fixed at 15px.

### Hierarchy
- **Display** (700, shared `--taille-score`, default 4rem, clamped 3rem to 16rem by script, line-height 1, tabular): pod tallies. The failure counter (3.6rem) and the database student count (4.2rem) use the same face at fixed sizes.
- **Headline** (700, 2.6rem, line-height 1): page titles on the Étudiants pages; traffic counters at 2.2rem and the replica count at 1.7rem share the role.
- **Title** (700, 1.15rem to 1.35rem): jersey codes on plates (1.35rem), request path steps, head rule values, event reasons, version on plate footers (1.15rem).
- **Body** (400 to 600, 1rem, line-height 1.4): copy, table cells, form fields, plate state lines (600, 1.15rem).
- **Label** (600, 0.72rem to 0.8rem, letter-spacing 0.08em to 0.1em, uppercase): the heading of a slate column or panel, head rule terms, table column heads. A label is the panel's own title, never a line above a larger heading.
- **Code** (400, 0.78rem): the equivalent kubectl command.

### Named Rules
**The Tabular Figures Rule.** Every number that changes is set in Barlow Condensed with tabular numerals, so a rolling tally never shifts its neighbours.

**The Equal Scores Rule.** All pod plates share one tally size, computed from the smallest plate. Two equal scores must read as equal; a bigger plate never means a bigger number.

## Layout

One projected viewport, no scrolling. The cluster page is a full-height column (`height: 100vh`, overflow hidden): a slate header bar (min 4.4rem) above a two-column board, left flexible and right fixed at 22rem, with 1.1rem gutters and 1.6rem outer margins. The left field stacks the request path strip, the node columns (one per worker node, equal widths, auto-flowing), and the request barcode with the failure counter beside it. The right bench stacks traffic numbers, demo controls with the kubectl command, and the event feed, which takes the remaining height and clips rather than scrolls.

Plates share their column: `repeat(auto-fit, minmax(9.5rem, 1fr))` with rows of at least 8.5rem, so a lone pod fills the column and many pods tile smaller. Spacing steps are 2px (barcode gaps, rules), 0.45rem, 0.7rem, 0.9rem, 1.1rem and 1.6rem.

The Étudiants pages are a centred 68rem column on the wall colour; the form card is capped at 34rem.

Below 1000px the board becomes a single column that scrolls, node columns stack, the head rule and "served by" readout hide, and the request path wraps without connectors.

### Named Rules
**The One Projection Rule.** The cluster dashboard fits a single 1440x900 and a single 1920x1080 viewport with nothing hidden below the fold. Add rows by shrinking plates, never by scrolling.

## Elevation & Depth

Flat. Depth is conveyed by material and by tone: slate frame behind, enamel plates in front, wall colour behind panels. No bevels, no gradients for volume, no offset shadows.

### Shadow Vocabulary
- **Served lift** (`box-shadow: 0 .35rem 1rem rgba(0,0,0,.35)`): on a pod plate for 350ms after it answered a request, together with the tally rolling up. It is a state response, never a resting style.
- **Switch thumb** (`box-shadow: 0 1px 2px rgba(0,0,0,.3)`): the contact shadow on the traffic switch knob, part of the control rather than a surface.

### Named Rules
**The Flat Enamel Rule.** Surfaces are flat at rest. The only surface shadow is the served lift, and it lasts as long as the tally's roll-up.

## Shapes

Square. Plates, slate columns, panels, the path steps, the command strip, the table and the form card all have sharp corners (0). Small radii exist only on things a hand touches: buttons and tabs (4px), text inputs (3px), the switch (pill). Borders are structural and heavy where they draw the board (2px slate outlines and 2px connectors on the request path) and hairline where they divide rows (1px rule colour).

Each pod plate carries a version band: a 0.45rem solid strip across its top edge, blue for v1, green for v2, red when failed, ink for the database plate. It is the live data channel of the rolling update, not ornament.

## Components

### Buttons
Scoreboard levers: solid yellow, flat, left-aligned label with a smaller line naming the concept it demonstrates.
- **Shape:** gently squared (4px).
- **Primary (demo):** yellow fill, ink text, 600 weight, padding 0.7rem 0.9rem, full width of the bench; sub-line at 0.78rem, 500 weight, in a dark olive (#3b3200).
- **Hover / Active:** brighter yellow (#ffd21a) on hover, pressed yellow on active, 150ms background transition. Focus is a 3px ink outline offset 2px (chalk-white inside the slate header).
- **Disabled:** rule-grey fill, soft-ink text, not-allowed cursor; used while an action is in flight or actions are disabled by configuration.
- **Stepper:** minus and plus as square yellow buttons with inline SVG bars around a wall-coloured count well.
- **Text actions (tables):** underlined 600-weight links, offset 0.2em.

### Navigation
- **Tabs in the slate header:** chalk text, 600 weight, padding 0.55rem 1rem, 4px radius. Hover lifts to lit slate with white text; the current page is an enamel tab with slate text, like a plate hung in the frame.
- **Head rule:** a definition list in the header naming what is on screen (namespace, deployment, revision, target image): uppercase chalk terms over condensed white values.

### Cards / Containers
- **Pod plate:** enamel, square, padding 1rem 0.9rem 0.6rem, version band on top. Head row: jersey code (#xxxxx, condensed 1.35rem) left, state line right. Body: the tally, right-aligned like a scoreboard. Footer: version and age.
- **Node column:** slate, padding 0.8rem, uppercase chalk label with Ready/NotReady at the right; a NotReady node is striped with deep slate at 135 degrees.
- **Panel:** enamel, square, padding 0.8rem 0.9rem, uppercase soft-ink label heading.
- **Database plate and volume:** an enamel plate with an ink band and the student count, sitting on a deep-slate volume strip that stays when the plate disappears.

### Inputs / Fields
- **Style:** white field, 2px rule-grey border, 3px radius, Barlow 1rem, padding 0.6rem 0.7rem; labels above in 600 at 0.9rem.
- **Focus:** border shifts to slate; no glow.
- **Error:** a pale red block (#fdeceb, text #8f1d14) above the form listing the problems.
- **Switch:** rule-grey pill track, enamel knob; checked turns the track yellow and slides the knob with a 200ms ease.

### Pod Lifecycle States (signature)
State is the plate's material, mapped one-to-one to the Kubernetes pod state:
- **Pending / creating:** no enamel, just a 2px dashed chalk outline on the slate; band at half opacity; chalk text.
- **Starting:** enamel replaced by a light diagonal hatch (#f1f2ee / #e2e5e1, 10px stripes) that moves continuously (1.2s linear), tally in soft ink.
- **Ready:** the white enamel plate.
- **Terminating:** opacity 0.38, greyscale, tally struck through.
- **Failed:** red band and red state line.
- Plates arrive with a 450ms scale-up from 0.94 and leave with a 400ms fade and shrink.

### Tally Roll-Up (signature)
When a pod answers a request, its tally digits rise into place (320ms, from 45% below at 0.2 opacity, `cubic-bezier(.16,1,.3,1)`) while the plate takes the served lift. All motion is removed under `prefers-reduced-motion`.

### Request Barcode
120 hairline bars, 2px apart, 2.6rem tall, one per recent request, coloured by the version that answered (blue / green) or red for a failure; idle slots are rule-grey. Beside it, the failure counter on slate turns fully red at the first failure.

### Command Strip
Under the demo buttons, a slate strip shows the equivalent kubectl command in Consolas, with an explanation line in chalk Barlow. It turns red if the command failed.

## Do's and Don'ts

### Do:
- **Do** keep yellow (jaune) on pressable controls only: buttons, the stepper, the checked switch.
- **Do** colour every version trace with v1 blue or v2 green, and use failure red only for failures.
- **Do** show pod state by changing the plate's material (dashed outline, moving hatch, enamel, greyed and struck, red band), driven by the real Kubernetes state.
- **Do** set all pod tallies at one shared size computed from the smallest plate.
- **Do** set every changing number in Barlow Condensed with tabular numerals.
- **Do** fit the cluster dashboard in one viewport at 1440x900 and 1920x1080, with the root size at `clamp(14px, 1.04vw, 21px)`.
- **Do** keep plates, columns and panels square; reserve 3px to 4px radii for buttons, tabs and fields.
- **Do** write UI copy in French.

### Don't:
- **Don't** use yellow on labels, highlights, badges or anything that cannot be pressed.
- **Don't** use blue or green for links, success messages or decoration; they belong to the versions.
- **Don't** add bevels, gradients for volume, glows or offset shadows; the only surface shadow is the served lift.
- **Don't** indicate state with coloured status dots or tile badges; the plate itself changes.
- **Don't** size a tally by its plate's area; equal scores must look equal.
- **Don't** let the cluster dashboard scroll at projection sizes.
- **Don't** place a small uppercase label above a larger heading; labels title their own panel or column.

# Changes

 - [Leandro] Added the Lucide icon library (moved from onedpo's `onedpo.console.Icons`) as `medulla.ui.icons.Icons`, also exported as `medulla.ui.Icons`. Every icon from https://lucide.dev/icons is available as an inline SVG `def <camelCaseName>(size: Int = 16): SvgElement` using `currentColor`; unused icons are dropped by the Scala.js linker. Regenerate for a new Lucide release with `scripts/generate-lucide-icons.py`.

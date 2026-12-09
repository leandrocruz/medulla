package medulla.ui.icons

/** Lucide stroke icons rendered as inline SVG. Icons use `currentColor` so they
 *  follow the parent's text color. Default size is 16, and every icon accepts a
 *  size override.
 *
 *  Every icon from https://lucide.dev/icons is available, named in camelCase
 *  (`circle-question-mark` -> `circleQuestionMark`; Scala keywords are
 *  back-quoted, e.g. Icons.`type`). Deprecated Lucide names forward to their
 *  replacement and are marked `@deprecated`.
 *
 *  The icons live in the generated `medulla.ui.icons.Lucide*` traits. To update
 *  to a newer Lucide release, run scripts/generate-lucide-icons.py. Unused icons
 *  are dropped by the Scala.js linker.
 */
object Icons extends LucideAll

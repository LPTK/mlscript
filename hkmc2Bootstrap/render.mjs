// GrammarDiagrams passes the live production tables on stdin. The diagrams
// share the vendored railway library with the small parsing example.
import { mkdirSync, readFileSync, writeFileSync } from "node:fs"
import { join } from "node:path"
import rr, { Options } from "../hkmc2/shared/src/test/mlscript-compile/apps/parsing/vendors/railroad/railroad.mjs"

Options.INTERNAL_ALIGNMENT = "left"
const grammar = JSON.parse(readFileSync(0, "utf8"))
const out = process.argv[2]
mkdirSync(out, { recursive: true })

const style = ".railroad-diagram a:hover text { text-decoration: underline }"

// Native SVG readers such as macOS Preview can ignore embedded stylesheets.
// Put the presentation attributes directly on the formatted SVG nodes.
function decorate(node, reference, links) {
  const { tagName, attrs, children } = node
  if (tagName === "a") links.push(node)
  const kind = attrs.class?.trim()
  if (kind === "non-terminal") reference = true
  if (tagName === "path") {
    Object.assign(attrs, { stroke: "#466179", "stroke-width": 1.6, fill: "none" })
  } else if (tagName === "rect") {
    Object.assign(attrs, {
      fill: reference ? "#e3f5ef" : "#fff4d8",
      stroke: reference ? "#188169" : "#b37428",
      "stroke-width": 1.3
    })
  } else if (tagName === "text") {
    Object.assign(attrs, {
      "font-family": "monospace", "font-size": kind === "comment" ? 12 : 14,
      "text-anchor": "middle", "font-weight": reference ? "bold" : "normal",
      fill: reference ? "#085a49" : kind === "comment" ? "#455570" : "#402909"
    })
  }
  if (Array.isArray(children)) children.forEach(child => decorate(child, reference, links))
}

function diagram(id, ...parts) {
  const drawing = rr.Diagram(...parts).format()
  const links = []
  decorate(drawing, false, links)
  const figure = `<figure id="${id}"><a class="save" href="${id}.svg">SVG</a>${drawing}</figure>`

  // Links target sections of the HTML page. Some standalone viewers
  // discard the entire <a> element, including its label.
  for (const link of links) {
    link.tagName = "g"
    delete link.attrs["xlink:href"]
  }
  writeFileSync(join(out, id + ".svg"), drawing.toStandalone(style))
  return figure
}

function ref(name, power = 0) {
  return rr.NonTerminal(power ? `${name}(${power})` : name, { href: "#" + name })
}

function separator() {
  return rr.Choice(0, rr.Terminal(","), rr.Terminal("newline"))
}

function items(name) {
  return rr.ZeroOrMore(ref(name), separator())
}

// Grouping belongs to the interpreter. Link each arm to the same
// continuation and prefix tables that supply its terminals.
function extensions(open, close, split) {
  const arm = () => rr.Sequence(
    rr.NonTerminal("term continuation", { href: "#bare-continue" }),
    rr.ZeroOrMore(rr.NonTerminal("continuation", { href: split ? "#branch" : "#bare-continue" }))
  )
  const next = split ? rr.Choice(0, arm(), ref("interlude")) : arm()
  return rr.Sequence(rr.Terminal(open), arm(), rr.ZeroOrMore(rr.Sequence(separator(), next)), rr.Terminal(close))
}

function groups(id, split) {
  return diagram(id, rr.Choice(0, extensions("{", "}", split), extensions("INDENT", "DEDENT", split)))
}

function step({ marker, kind, power, optional }) {
  const operand = ref(kind, power)
  const path = marker ? rr.Sequence(rr.Terminal(marker), operand) : operand
  return optional ? rr.Optional(path) : path
}

function start(first) {
  if (!Array.isArray(first)) return rr.Terminal(first)
  const [open, kind, close] = first
  return rr.Sequence(rr.Terminal(open), items(kind), rr.Terminal(close))
}

// Factor the common tail only when the powers and optional paths also
// agree. Keep grouped terminals separate to show their inner item kind.
function choices(kind, continuation) {
  const groups = new Map()
  for (const { first, left, tail, resume } of kind.rules) {
    if (Boolean(left) !== continuation) continue
    const key = JSON.stringify([left, tail, resume, Array.isArray(first) && first])
    if (!groups.has(key)) groups.set(key, { firsts: [], left, tail, resume })
    groups.get(key).firsts.push(first)
  }
  if (!groups.size) return ""
  const role = continuation ? "continue" : "start"
  const rows = Array.from(groups.values(), ({ firsts, left, tail, resume }) => {
    const alternatives = firsts.map(start)
    const head = alternatives.length === 1 ? alternatives[0] : rr.Choice(0, ...alternatives)
    const guard = left ? [rr.Comment(`${left} > p`)] : []
    const end = resume ? [rr.Comment("continue as"), ref(resume)] : []
    return rr.Sequence(...guard, head, ...tail.map(step), ...end)
  })
  const choice = rows.length === 1 ? rows[0] : rr.Choice(0, ...rows)
  return `<h3>${continuation ? "Continue" : "Start"}</h3>${diagram(kind.name + "-" + role, choice)}`
}

function section(kind) {
  const parent = kind.parent
    ? `<p>Also accepts <a href="#${kind.parent}">${kind.parent}</a>. Local choices take priority for the same terminal and role.</p>`
    : ""
  const spacing = kind.adjacent ? "<p>Each continuation must touch the preceding token.</p>" : ""
  const start = choices(kind, false)
  const next = choices(kind, true)
  // A derived kind may inherit either half of the rule through several parents.
  function link(role) {
    let owner = kind
    while (owner && !owner.rules.some(rule => Boolean(rule.left) === (role === "continue"))) {
      owner = grammar.find(candidate => candidate.name === owner.parent)
    }
    return owner && rr.NonTerminal(role, { href: `#${owner.name}-${role}` })
  }
  const prefix = link("start")
  const continuation = link("continue")
  const loop = prefix && continuation
    ? diagram(kind.name + "-rule", prefix, rr.ZeroOrMore(continuation))
    : prefix || continuation ? "" : "<p>End the operand and return to the caller.</p>"
  return `<section id="${kind.name}"><h2>${kind.name}<small>(p)</small></h2>${parent}${spacing}
    ${loop}${start}${next}</section>`
}

const nav = grammar.map(k => `<a href="#${k.name}">${k.name}</a>`)
const html = `<!doctype html>
<html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width">
<title>MLscript grammar · Railway diagrams</title>
<style>
${style}
body { margin: auto; max-width: 64rem; padding: 0 1rem 5rem; font: 16px/1.56 system-ui; color: #18314a; background: #f5f7f9 }
h1, h2 { letter-spacing: -.04em; margin-bottom: .3em }
h2 { font-size: 2rem }
h3, .save { font-size: .78rem; text-transform: uppercase; letter-spacing: .12em }
small, .save { color: #49637c }
nav { position: sticky; top: 0; padding: .9rem 0; background: #f5f7f9; border-bottom: 1px solid #b8cbcd; overflow: auto; white-space: nowrap }
nav a { margin-right: 1rem; font-weight: 600 }
section, figure { scroll-margin-top: 4rem }
figure { background: white; margin: .6rem 0; border: 1px solid #dde5eb; border-radius: .6rem; overflow: auto }
svg { display: block }
.save { float: right; padding: .8rem }
a { color: #096652 }
p { margin-top: .4rem; max-width: 78ch }
</style>
<h1>MLscript grammar</h1>
<nav><a href="#program">program</a><a href="#groups">groups</a>${nav.join("")}</nav>
<section id="program"><h2>program</h2>
${diagram("statements", items("statement"))}
<p>Read one start, then repeat continuations while the left power exceeds <i>p</i>.
Each green box calls a rule at the indicated power, or zero when omitted.
Symbolic operators supply their own left and right powers <i>L</i> and <i>R</i>.</p>
<p>Commas separate items. A newline begins a sibling unless a pending clause matches,
a required operand starts there, or only a continuation fits. A deeper group can supply
an operand or continue the preceding expression.</p></section>
<section id="groups"><h2>Continuation groups</h2>
<p>The first operator or selection chooses the left operand by its binding power.
A single hanging line continues at the current power. Braces end the group explicitly.</p>
<h3>Expression chain</h3>
${groups("chain", false)}
<p>Each arm extends the result of the preceding arm.</p>
<h3>Conditional split</h3>
${groups("split", true)}
<p>The tests share one evaluation of the left operand. An interlude stands on its own.
The branch rule adds the possible endings of a test to the term continuations.</p></section>
${grammar.map(section).join("")}</html>`
writeFileSync(join(out, "index.html"), html)

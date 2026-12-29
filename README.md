# Clojurelings

```
   ____ _        _                _ _
  / ___| | ___  (_)_   _ _ __ ___| (_)_ __   __ _ ___
 | |   | |/ _ \ | | | | | '__/ _ \ | | '_ \ / _` / __|
 | |___| | (_) || | |_| | | |  __/ | | | | | (_| \__ \
  \____|_|\___/_/ |\__,_|_|  \___|_|_|_| |_|\__, |___/
              |__/                          |___/
```

**Rustlings, for Clojure.** 60 small, focused exercises across 19 tracks and 4 quizzes to get you fluent in reading and writing idiomatic Clojure — from prefix expressions and immutable collections to STM, macros, transducers, `clojure.spec`, and a mini Lisp evaluator capstone.

Curriculum ideas and progression are inspired by [Rustlings](https://github.com/rust-lang/rustlings) and the companion `clojure-runnable-playground` (adapted around generic banking & pure functional examples).

## Prerequisites

- [Babashka](https://babashka.org/) (`bb`) — powers the interactive CLI and runs isolated exercises in ~10ms.
- *(Optional)* [Clojure CLI](https://clojure.org/guides/install_clojure) (`clj`) — supported via `--jvm` and `deps.edn` for full JVM Clojure and REPL editors (Calva, CIDER, Conjure, Cursive, `clojure-lsp`).

## Quick Start

```bash
cd clojurelings
./clojurelings          # Starts interactive watch mode!
./clojurelings nvc      # Opens attached nvc (Neovim + Conjure + auto-connected bb nREPL)!
```

Or via Babashka tasks:

```bash
bb watch                # Interactive watch mode
bb nvc                  # Attached nvc REPL-driven editor mode
bb list                 # See all 60 exercises and progress
bb run intro1           # Run a single exercise
bb hint intro2          # Show a hint
bb verify               # Verify exercises in order
bb test                 # Run the Clojurelings self-test suite
```

## Attached `nvc` Editor Mode (REPL-Driven)

Built to pair seamlessly with [`nvc`](https://github.com/eduardorezaghi/personal-nvim-configuration/tree/clojure) (Neovim + `lazy.nvim` + Conjure + `vim-sexp` + Telescope + `which-key` + `clojure-lsp`, Hazyland dark theme).

Run `./clojurelings nvc` for an all-in-one REPL-driven session:
- **Auto-managed nREPL**: defaults to **`bb nrepl-server`** (~0.10s) for instant startup and identical behavior with the per-save checker. Pass `--jvm` (`./clojurelings --jvm nvc`) — or press `,cF` inside `nvc` — to use **`fast-repl`** (full JVM Clojure + `cider-nrepl` in ~0.65s via `bb fast-repl-build` / `.dev/`).
- Keeps **100%** of `nvc`'s Helix (`<Space>f`, `<Space>/`, `<Space>s`, `<Space>b`, `<Space>d`, `<Space>h`/`F9`, `<Space>l`), VSCodium/Calva (`Enter`, `<Space>e`, `Alt+Enter`, `Ctrl+Enter`, `Alt+R *`, `Alt+T`, `Shift+Alt+K/J`, `Alt+Up/Down`, `Ctrl+S`), Conjure, `vim-sexp`, and `clojure-lsp` shortcuts intact with zero conflicts.
- Docks a Hazyland-themed `[Clojurelings]` status panel at the bottom that automatically re-runs on every `:w` / `Ctrl+S`.
- Registers a dedicated `<Space>x` **Clojurelings** group in `which-key`:

| Shortcut | Command | Action |
|---|---|---|
| `<Space>xn` / `]x` / `<Space>n` | `:CljNext` | Advance to the next pending exercise and open its buffer |
| `<Space>xp` / `[x` | `:CljPrev` | Open the previous exercise |
| `<Space>xl` / `F10` | `:CljList` | Fuzzy Telescope exercise picker with live code preview |
| `<Space>xh` | `:CljHint` | Toggle exercise hint in the status panel |
| `<Space>xr` | `:CljReset` | Reset current exercise to its template and reload buffer |
| `<Space>xs` | `:CljSolution` | Reveal & open the reference solution in a side-by-side split |
| `<Space>xt` | `:CljRun` | Re-run current exercise check on demand |
| `<Space>xc` | `:CljCheckAll` | Check all 60 exercises in parallel |
| `<Space>xP` / `<Space>p` | `:CljPanel` | Toggle the docked status panel |

## How It Works

1. Start `./clojurelings` (watch mode).
2. Open the current exercise path shown in the terminal (starting with `exercises/00_intro/intro1.clj`) in your editor.
3. Edit and save the file — Clojurelings automatically re-runs it in an isolated process (~10ms!).
4. When an exercise passes:
   - Your progress is saved in `.clojurelings-state.txt`.
   - The idiomatic reference solution is automatically revealed in `solutions/<track>/<name>.clj` so you can compare approaches!
   - Press **`n`** to move on to the next exercise (or keep experimenting!).

### Watch Mode Keys

| Key | Action |
|---|---|
| `n` | Advance to the next pending exercise (after solving current) |
| `h` | Toggle the hint for the current exercise |
| `l` | Open the exercise list & jump to any exercise by `#` or name |
| `r` | Reset the current exercise back to its starting template |
| `s` | Reveal the reference solution in `solutions/` |
| `c` | Check all 60 exercises in parallel and sync progress |
| `q` | Quit watch mode |

### CLI Commands

```bash
./clojurelings [FLAGS] [COMMAND] [ARGS]

Commands:
  watch                 Start interactive watch mode (default)
  run [name]            Run a single exercise (or the current one)
  hint [name]           Show the hint for an exercise (or the current one)
  list                  List all exercises (--solved / --unsolved)
  verify                Run exercises in order; use --all to check all in parallel
  next                  Advance to the next pending exercise
  reset <name>          Restore an exercise to its initial state
  reset-all             Reset all exercises, solution stubs, and progress
  solution <name>       Print and reveal the reference solution
  init                  Ensure all workspace files exist

Flags:
  --jvm                 Run exercises on JVM Clojure (`clj`) instead of Babashka (`bb`)
  --no-color            Disable ANSI colors
  -h, --help            Print help
  -v, --version         Print version
```

## Curriculum (60 Exercises)

| Track | Exercises | Topics |
|---|---|---|
| `00_intro` | `intro1`–`intro2` | Welcome, `println`, watch workflow |
| `01_expressions` | `expressions1`–`expressions3` | Prefix arithmetic, exact ratios, keywords, strings |
| `02_bindings` | `bindings1`–`bindings3` | `def`, `let`, sequential shadowing, `do` |
| `03_functions` | `functions1`–`functions4` | `defn`, implicit returns, multi-arity, variadics, closures |
| `04_conditionals` | `conditionals1`–`conditionals3` | `if` & truthiness, `cond`, `case`, `when`, `if-let`, `when-let` |
| `quizzes` | **`quiz1`** | Bulk pricing & bank transfer fee calculator |
| `05_collections` | `collections1`–`collections4` | Vectors, lists, maps, immutability, sets, `get-in`/`assoc-in`/`update-in` |
| `06_destructuring` | `destructuring1`–`destructuring3` | Sequential, associative (`:keys`, `:or`, `:as`), nested & kwargs |
| `07_sequences` | `sequences1`–`sequences5` | `map`, `filter`/`keep`/`some`, `reduce`/`reductions`, `group-by`/`frequencies`, lazy streams & `for` |
| `08_threading` | `threading1`–`threading3` | `->`, `->>`, `some->`, `cond->`, `juxt` |
| `quizzes` | **`quiz2`** | `top-words` & bank statement summary pipeline |
| `09_recursion` | `recursion1`–`recursion3` | `loop`/`recur`, tree recursion & `clojure.walk/postwalk`, `memoize` & `trampoline` |
| `10_namespaces` | `namespaces1`–`namespaces2` | `:require`/`:as`/`:refer`, `defn-`, `^:dynamic` & `binding` |
| `11_errors` | `errors1`–`errors3` | `try`/`catch`/`finally`, `ex-info`/`ex-data`, result maps & `:pre` conditions |
| `12_polymorphism` | `polymorphism1`–`polymorphism3` | `defmulti`/`defmethod`, `defprotocol`/`extend-type`, `defrecord` |
| `13_state` | `state1`–`state4` | `atom`/`swap!`, `:validator`/`add-watch`, STM `ref`/`dosync`/`alter`, `future`/`promise`/`delay`/`agent` |
| `quizzes` | **`quiz3`** | Event-sourced bank ledger |
| `14_macros` | `macros1`–`macros3` | `defmacro`, syntax-quote/unquote, `~@` splicing & auto-gensym, homoiconic `infix` |
| `15_interop` | `interop1`–`interop2` | Java methods/constructors/`doto`, `BigDecimal` money & `java.time.LocalDate` |
| `16_testing` | `testing1`–`testing2` | `clojure.test` (`is`, `are`, `thrown-with-msg?`), TDD bug hunt |
| `17_transducers` | `transducers1`–`transducers2` | Composing transducers (`into`, `transduce`), `cat`/`dedupe`, custom transducers |
| `18_spec` | `spec1`–`spec2` | `clojure.spec.alpha` (`s/def`, `s/and`, `s/or`, `s/keys`, `s/explain-data`) |
| `quizzes` | **`quiz4`** | **Final Capstone**: Mini Lisp evaluator with closures |

## Editor / REPL Workflow

- **Neovim (`nvc`)**: Run `./clojurelings nvc` (Babashka nREPL by default; `./clojurelings --jvm nvc` or `,cF` for JVM `fast-repl`). Manual `,cj` inside `clojurelings/` also defaults to Babashka.
- **VS Code (Calva)**: `.vscode/settings.json` configures **Clojurelings (Babashka)** as the default auto-selected Jack-in & Connect sequence, with **Clojurelings (JVM fast-repl)** configured alongside it in `calva.replConnectSequences`.
- **Other editors (CIDER, Cursive, Conjure)**: `bb.edn`, `deps.edn`, `.lsp/config.edn`, and `.clj-kondo/config.edn` are ready out of the box while `./clojurelings` watches your saves in the terminal.

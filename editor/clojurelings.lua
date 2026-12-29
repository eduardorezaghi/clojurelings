-- Clojurelings companion plugin for `nvc` (eduardorezaghi/personal-nvim-configuration, `clojure` branch).
-- Loaded automatically by `./clojurelings nvc` via `-S editor/clojurelings.lua`.
--
-- Preserves 100% of `nvc`'s Helix (`hx`), VSCodium/Calva, Conjure, vim-sexp,
-- and clojure-lsp shortcuts without a single conflict:
--   Eval:   Enter / ,ee (form)   <Space>e / ,er / Alt+Enter (root)   Alt+R l / ,eb (buffer)
--   REPL:   Alt+R o / ,ll (log)  Alt+T / ,tn (ns tests)              ,K (REPL docs)
--   Search: <Space>f / Ctrl+P    <Space>/ (rg)  <Space>s (symbols)   <Space>h / F9 (cheat sheet)
--   Save:   Ctrl+S / :w  -> auto-runs the current exercise check!
--
-- Clojurelings shortcuts (dedicated <Space>x group, registered in which-key):
--   <Space>xn  / ]x / <Space>n   Next pending exercise
--   <Space>xp  / [x              Previous exercise
--   <Space>xl  / F10             Telescope exercise picker (with live code preview)
--   <Space>xh                    Toggle exercise hint
--   <Space>xr                    Reset current exercise
--   <Space>xs                    Open reference solution split
--   <Space>xt                    Re-run current exercise check
--   <Space>xc                    Check all 60 exercises in parallel
--   <Space>xP  / <Space>p        Toggle status panel

local root = vim.env.CLOJURELINGS_ROOT or vim.fn.getcwd()
local nrepl_port = vim.env.CLOJURELINGS_PORT
local nrepl_kind = vim.env.CLOJURELINGS_NREPL_KIND or "bb"
local use_jvm = vim.env.CLOJURELINGS_JVM == "1"
local cli_bin = root .. "/clojurelings"

local state = {
  panel_buf = nil,
  panel_win = nil,
  panel_hidden = false,
  show_hint = false,
  last_output = {},
  last_ok = false,
  current_ex = nil,
  status = nil,
}

local ns_id = vim.api.nvim_create_namespace("clojurelings_panel")

-- Hazyland-matched highlight groups for the docked panel
local function setup_highlights()
  vim.api.nvim_set_hl(0, "ClojurelingsOk", { fg = "#5de4c7", bold = true })
  vim.api.nvim_set_hl(0, "ClojurelingsErr", { fg = "#d0679d", bold = true })
  vim.api.nvim_set_hl(0, "ClojurelingsWarn", { fg = "#fffac2", bold = true })
  vim.api.nvim_set_hl(0, "ClojurelingsTitle", { fg = "#add7ff", bold = true })
  vim.api.nvim_set_hl(0, "ClojurelingsMuted", { fg = "#767c9d" })
end
setup_highlights()

local function cli_cmd(args)
  local cmd = { cli_bin, "--no-color" }
  if use_jvm then
    table.insert(cmd, "--jvm")
  end
  for _, a in ipairs(args) do
    table.insert(cmd, a)
  end
  return cmd
end

local function cli_sync(args)
  local res = vim.system(cli_cmd(args), { cwd = root, text = true }):wait()
  return res.code or 1, res.stdout or "", res.stderr or ""
end

local function cli_async(args, on_done)
  vim.system(cli_cmd(args), { cwd = root, text = true }, function(res)
    vim.schedule(function()
      on_done(res.code or 1, res.stdout or "", res.stderr or "")
    end)
  end)
end

local function fetch_status_sync()
  local code, out = cli_sync({ "status", "--json" })
  if code == 0 and out ~= "" then
    local ok, decoded = pcall(vim.json.decode, out)
    if ok then
      state.status = decoded
      state.current_ex = decoded.current
      return decoded
    end
  end
  return state.status
end

local function exercise_name_from_path(filepath)
  if not filepath or filepath == "" then
    return nil
  end
  local abs = vim.fs.normalize(vim.fn.fnamemodify(filepath, ":p"))
  local norm_root = vim.fs.normalize(root)
  local prefix = norm_root .. "/exercises/"
  if vim.startswith(abs, prefix) then
    return vim.fn.fnamemodify(abs, ":t:r")
  end
  return nil
end

local function current_exercise_name()
  local from_buf = exercise_name_from_path(vim.api.nvim_buf_get_name(0))
  if from_buf then
    return from_buf
  end
  if state.current_ex then
    return state.current_ex
  end
  local st = fetch_status_sync()
  return st and st.current or nil
end

local function ensure_panel()
  if state.panel_hidden then
    return nil
  end
  if not (state.panel_buf and vim.api.nvim_buf_is_valid(state.panel_buf)) then
    state.panel_buf = vim.api.nvim_create_buf(false, true)
    vim.bo[state.panel_buf].buftype = "nofile"
    vim.bo[state.panel_buf].bufhidden = "hide"
    vim.bo[state.panel_buf].swapfile = false
    vim.bo[state.panel_buf].modifiable = false
    vim.bo[state.panel_buf].filetype = "clojurelings"
    pcall(vim.api.nvim_buf_set_name, state.panel_buf, "[Clojurelings]")
  end

  if not (state.panel_win and vim.api.nvim_win_is_valid(state.panel_win)) then
    local prev_win = vim.api.nvim_get_current_win()
    vim.cmd("botright 13split")
    state.panel_win = vim.api.nvim_get_current_win()
    vim.api.nvim_win_set_buf(state.panel_win, state.panel_buf)
    vim.wo[state.panel_win].number = false
    vim.wo[state.panel_win].relativenumber = false
    vim.wo[state.panel_win].signcolumn = "no"
    vim.wo[state.panel_win].wrap = true
    vim.wo[state.panel_win].winfixheight = true
    vim.wo[state.panel_win].cursorline = false
    if vim.api.nvim_win_is_valid(prev_win) then
      vim.api.nvim_set_current_win(prev_win)
    end
  end
  return state.panel_buf
end

local function apply_highlights(buf, lines)
  vim.api.nvim_buf_clear_namespace(buf, ns_id, 0, -1)
  for idx, line in ipairs(lines) do
    local lnum = idx - 1
    if vim.startswith(line, "✓") or vim.startswith(line, "Solved!") then
      vim.api.nvim_buf_add_highlight(buf, ns_id, "ClojurelingsOk", lnum, 0, -1)
    elseif vim.startswith(line, "✗") or vim.startswith(line, "FAIL ") or vim.startswith(line, "ERROR ") then
      vim.api.nvim_buf_add_highlight(buf, ns_id, "ClojurelingsErr", lnum, 0, -1)
    elseif vim.startswith(line, "Hint ") or vim.startswith(line, "Tip:") then
      vim.api.nvim_buf_add_highlight(buf, ns_id, "ClojurelingsWarn", lnum, 0, -1)
    elseif vim.startswith(line, "💡") or vim.startswith(line, "Progress:") or vim.startswith(line, "Clojurelings") then
      vim.api.nvim_buf_add_highlight(buf, ns_id, "ClojurelingsTitle", lnum, 0, -1)
    elseif vim.startswith(line, "───") or vim.startswith(line, "Exercise:") or vim.startswith(line, "nvc:") then
      vim.api.nvim_buf_add_highlight(buf, ns_id, "ClojurelingsMuted", lnum, 0, -1)
    end
  end
end

local function render_panel(extra_lines)
  local buf = ensure_panel()
  if not buf then
    return
  end

  local st = state.status
  local prog = ""
  if st and st.total and st.total > 0 then
    local pct = math.floor((st.done_count * 100 / st.total) + 0.5)
    prog = string.format("Progress: %d/%d (%d%%)  |  Exercise: %s  |  nREPL: %s:%s",
      st.done_count, st.total, pct, state.current_ex or st.current or "?", nrepl_kind, nrepl_port or "off")
  else
    prog = "Clojurelings"
  end

  local lines = {
    prog,
    "Exercise: <Space>xn/]x next  <Space>xp/[x prev  <Space>xh hint  <Space>xl/F10 picker  <Space>xr reset  <Space>xs sol  <Space>p panel",
    "nvc:      Enter eval form  <Space>e root  Ctrl+S save&check  Alt+R l buf  Alt+T tests  F9 cheatsheet",
    "───────────────────────────────────────────────────────────────────────────────────────────────────────────────",
  }

  for _, l in ipairs(state.last_output) do
    table.insert(lines, l)
  end

  if extra_lines then
    for _, l in ipairs(extra_lines) do
      table.insert(lines, l)
    end
  end

  vim.bo[buf].modifiable = true
  vim.api.nvim_buf_set_lines(buf, 0, -1, false, lines)
  vim.bo[buf].modifiable = false
  apply_highlights(buf, lines)
end

local function split_lines(s)
  if not s or s == "" then
    return {}
  end
  local trimmed = s:gsub("\n+$", "")
  return vim.split(trimmed, "\n", { plain = true })
end

local function find_editor_win()
  for _, win in ipairs(vim.api.nvim_list_wins()) do
    if win ~= state.panel_win then
      local buf = vim.api.nvim_win_get_buf(win)
      if vim.bo[buf].buftype == "" then
        return win
      end
    end
  end
  return vim.api.nvim_get_current_win()
end

local function open_exercise_file(rel_path)
  local full = root .. "/" .. rel_path
  local win = find_editor_win()
  if vim.api.nvim_win_is_valid(win) then
    vim.api.nvim_set_current_win(win)
  end
  vim.cmd("edit " .. vim.fn.fnameescape(full))
end

local function run_exercise(ex_name)
  ex_name = ex_name or current_exercise_name()
  if not ex_name then
    return
  end
  state.current_ex = ex_name
  state.last_output = { "Running " .. ex_name .. "..." }
  render_panel()

  cli_async({ "run", ex_name }, function(code, out, err)
    local combined = out
    if err ~= "" then
      combined = combined .. "\n" .. err
    end
    state.last_ok = (code == 0)
    state.last_output = split_lines(combined)
    if state.last_ok then
      table.insert(state.last_output, "")
      table.insert(state.last_output, "Solved! Press <Space>xn (or ]x) for next exercise, or <Space>xs to compare solution.")
    end
    fetch_status_sync()
    if state.show_hint then
      local _, hint_out = cli_sync({ "hint", ex_name })
      render_panel(split_lines(hint_out))
    else
      render_panel()
    end
  end)
end

local function jump_to_item(item)
  if not item then
    return
  end
  state.show_hint = false
  cli_sync({ "jump", item.name })
  fetch_status_sync()
  open_exercise_file(item.path)
  run_exercise(item.name)
end

local function cmd_next()
  local code, out, err = cli_sync({ "next" })
  if code ~= 0 then
    vim.notify(vim.trim(out .. " " .. err), vim.log.levels.WARN)
    return
  end
  state.show_hint = false
  local st = fetch_status_sync()
  if st and st.path then
    open_exercise_file(st.path)
    run_exercise(st.current)
  else
    vim.notify(vim.trim(out), vim.log.levels.INFO)
  end
end

local function cmd_prev()
  local st = fetch_status_sync()
  if not (st and st.exercises and #st.exercises > 0) then
    return
  end
  local cur_name = current_exercise_name()
  local cur_idx = 1
  for i, item in ipairs(st.exercises) do
    if item.name == cur_name then
      cur_idx = i
      break
    end
  end
  local prev_idx = ((cur_idx - 2) % #st.exercises) + 1
  jump_to_item(st.exercises[prev_idx])
end

local function cmd_hint()
  state.show_hint = not state.show_hint
  if state.show_hint then
    local ex = current_exercise_name()
    local _, hint_out = cli_sync({ "hint", ex or "" })
    render_panel(split_lines(hint_out))
  else
    render_panel()
  end
end

local function cmd_list()
  local st = fetch_status_sync()
  if not (st and st.exercises) then
    vim.notify("Could not load Clojurelings exercise list.", vim.log.levels.ERROR)
    return
  end

  local ok_tel, pickers = pcall(require, "telescope.pickers")
  if ok_tel then
    local finders = require("telescope.finders")
    local conf = require("telescope.config").values
    local actions = require("telescope.actions")
    local action_state = require("telescope.actions.state")
    local previewers = require("telescope.previewers")

    pickers.new({}, {
      prompt_title = string.format("Clojurelings Exercises (%d/%d solved)", st.done_count or 0, st.total or #st.exercises),
      finder = finders.new_table({
        results = st.exercises,
        entry_maker = function(item)
          local mark = item.current and "▶" or (item.done and "✓" or "○")
          local label = string.format("%2d. %s %-18s  [%s]", item.index, mark, item.name, item.topic)
          return {
            value = item,
            display = label,
            ordinal = string.format("%02d %s %s %s", item.index, item.name, item.topic, item.done and "done" or "pending"),
            path = root .. "/" .. item.path,
          }
        end,
      }),
      sorter = conf.generic_sorter({}),
      previewer = previewers.vim_buffer_cat.new({}),
      attach_mappings = function(prompt_bufnr)
        actions.select_default:replace(function()
          actions.close(prompt_bufnr)
          local selection = action_state.get_selected_entry()
          if selection and selection.value then
            jump_to_item(selection.value)
          end
        end)
        return true
      end,
    }):find()
    return
  end

  vim.ui.select(st.exercises, {
    prompt = "Clojurelings — Jump to exercise:",
    format_item = function(item)
      local mark = item.current and "▶" or (item.done and "✓" or "○")
      return string.format("%2d. %s %-18s  [%s]", item.index, mark, item.name, item.topic)
    end,
  }, function(choice)
    if choice then
      jump_to_item(choice)
    end
  end)
end

local function cmd_reset()
  local ex = current_exercise_name()
  if not ex then
    return
  end
  local code, out, err = cli_sync({ "reset", ex })
  if code ~= 0 then
    vim.notify(vim.trim(out .. " " .. err), vim.log.levels.ERROR)
    return
  end
  state.show_hint = false
  local win = find_editor_win()
  if vim.api.nvim_win_is_valid(win) then
    vim.api.nvim_set_current_win(win)
    vim.cmd("edit!")
  end
  vim.notify("Reset " .. ex, vim.log.levels.INFO)
  run_exercise(ex)
end

local function cmd_solution()
  local ex = current_exercise_name()
  if not ex then
    return
  end
  local code, _, err = cli_sync({ "solution", ex })
  if code ~= 0 then
    vim.notify(vim.trim(err), vim.log.levels.ERROR)
    return
  end
  local st = fetch_status_sync()
  local sol_path = nil
  if st and st.exercises then
    for _, item in ipairs(st.exercises) do
      if item.name == ex then
        sol_path = item.solution_path
        break
      end
    end
  end
  if sol_path then
    local win = find_editor_win()
    if vim.api.nvim_win_is_valid(win) then
      vim.api.nvim_set_current_win(win)
    end
    vim.cmd("vsplit " .. vim.fn.fnameescape(root .. "/" .. sol_path))
    vim.bo.modifiable = false
    vim.bo.readonly = true
  end
end

local function cmd_check_all()
  state.last_output = { "Checking all 60 exercises in parallel..." }
  render_panel()
  cli_async({ "verify", "--all" }, function(_, out, err)
    state.last_output = split_lines(out .. (err ~= "" and ("\n" .. err) or ""))
    fetch_status_sync()
    render_panel()
  end)
end

local function cmd_toggle_panel()
  if state.panel_win and vim.api.nvim_win_is_valid(state.panel_win) then
    vim.api.nvim_win_close(state.panel_win, true)
    state.panel_win = nil
    state.panel_hidden = true
  else
    state.panel_hidden = false
    render_panel()
  end
end

-- User commands
vim.api.nvim_create_user_command("CljRun", function() run_exercise() end, { desc = "Run current Clojurelings exercise" })
vim.api.nvim_create_user_command("CljNext", cmd_next, { desc = "Advance to next Clojurelings exercise" })
vim.api.nvim_create_user_command("CljPrev", cmd_prev, { desc = "Open previous Clojurelings exercise" })
vim.api.nvim_create_user_command("CljHint", cmd_hint, { desc = "Toggle Clojurelings hint" })
vim.api.nvim_create_user_command("CljList", cmd_list, { desc = "Pick a Clojurelings exercise (Telescope)" })
vim.api.nvim_create_user_command("CljReset", cmd_reset, { desc = "Reset current Clojurelings exercise" })
vim.api.nvim_create_user_command("CljSolution", cmd_solution, { desc = "Open reference solution in split" })
vim.api.nvim_create_user_command("CljCheckAll", cmd_check_all, { desc = "Verify all Clojurelings exercises" })
vim.api.nvim_create_user_command("CljPanel", cmd_toggle_panel, { desc = "Toggle Clojurelings status panel" })

-- Zero-conflict keymaps aligned with `personal-nvim-configuration/tree/clojure`:
-- All nvc Helix (<Space>f / b s d h l t) and Calva (Enter, <Space>e, Alt+R, Alt+T, F9) stay intact!
vim.keymap.set("n", "<leader>xn", cmd_next, { desc = "Clojurelings: Next exercise" })
vim.keymap.set("n", "<leader>n", cmd_next, { desc = "Clojurelings: Next exercise" })
vim.keymap.set("n", "]x", cmd_next, { desc = "Clojurelings: Next exercise" })
vim.keymap.set("n", "<leader>xp", cmd_prev, { desc = "Clojurelings: Previous exercise" })
vim.keymap.set("n", "[x", cmd_prev, { desc = "Clojurelings: Previous exercise" })
vim.keymap.set("n", "<leader>xl", cmd_list, { desc = "Clojurelings: Exercise picker (Telescope)" })
vim.keymap.set("n", "<F10>", cmd_list, { desc = "Clojurelings: Exercise picker (F10)" })
vim.keymap.set("n", "<leader>xh", cmd_hint, { desc = "Clojurelings: Toggle exercise hint" })
vim.keymap.set("n", "<leader>xr", cmd_reset, { desc = "Clojurelings: Reset exercise" })
vim.keymap.set("n", "<leader>xs", cmd_solution, { desc = "Clojurelings: Open solution split" })
vim.keymap.set("n", "<leader>xt", function() run_exercise() end, { desc = "Clojurelings: Run exercise" })
vim.keymap.set("n", "<leader>xc", cmd_check_all, { desc = "Clojurelings: Check all exercises" })
vim.keymap.set("n", "<leader>xP", cmd_toggle_panel, { desc = "Clojurelings: Toggle panel" })
vim.keymap.set("n", "<leader>p", cmd_toggle_panel, { desc = "Clojurelings: Toggle panel" })

-- Auto-run on save (including Ctrl+S) & keep state synced when switching exercise buffers
local group = vim.api.nvim_create_augroup("Clojurelings", { clear = true })

vim.api.nvim_create_autocmd("BufWritePost", {
  group = group,
  pattern = "*.clj",
  callback = function(ev)
    local ex = exercise_name_from_path(ev.file)
    if ex then
      run_exercise(ex)
    end
  end,
})

vim.api.nvim_create_autocmd("BufEnter", {
  group = group,
  pattern = "*.clj",
  callback = function(ev)
    local ex = exercise_name_from_path(ev.file)
    if ex and ex ~= state.current_ex then
      state.current_ex = ex
      state.show_hint = false
      cli_async({ "jump", ex }, function()
        fetch_status_sync()
        render_panel()
      end)
    end
  end,
})

-- Startup: register which-key group, connect Conjure to the managed nREPL, and run initial exercise
vim.api.nvim_create_autocmd("VimEnter", {
  group = group,
  once = true,
  callback = vim.schedule_wrap(function()
    local ok_wk, wk = pcall(require, "which-key")
    if ok_wk and wk.add then
      wk.add({
        { "<leader>x", group = "Clojurelings" },
        { "<leader>n", desc = "Clojurelings: Next exercise" },
        { "<leader>p", desc = "Clojurelings: Toggle panel" },
      })
    end
    fetch_status_sync()
    if nrepl_port and nrepl_port ~= "" then
      vim.defer_fn(function()
        pcall(vim.cmd, "ConjureConnect " .. nrepl_port)
      end, 120)
    end
    run_exercise()
  end),
})

(ns clojurelings.cli
  (:require [cheshire.core :as json]
            [clojure.string :as str]
            [clojurelings.manifest :as manifest]
            [clojurelings.nvc :as nvc]
            [clojurelings.runner :as runner]
            [clojurelings.solutions :as solutions]
            [clojurelings.state :as state]
            [clojurelings.ui :as ui]
            [clojurelings.watch :as watch]))

(def version "0.1.0")

(defn- print-help!
  []
  (println
   (str (ui/bold-cyan "clojurelings") " " (ui/dim (str "v" version))
        " — Small exercises to get you used to reading and writing Clojure!\n\n"
        (ui/bold "USAGE:\n")
        "  ./clojurelings [FLAGS] [COMMAND] [ARGS]\n\n"
        (ui/bold "COMMANDS:\n")
        "  " (ui/bold "watch") "                 Start interactive watch mode (default when no command given)\n"
        "  " (ui/bold "nvc") "                   Launch nvc (Neovim + Conjure) with auto-connected nREPL & synced panel\n"
        "  " (ui/bold "run [name]") "            Run a single exercise (or the current one)\n"
        "  " (ui/bold "hint [name]") "           Show the hint for an exercise (or the current one)\n"
        "  " (ui/bold "list") "                  List all exercises with status (--solved / --unsolved)\n"
        "  " (ui/bold "status") "                Show current progress summary (use --json for tooling)\n"
        "  " (ui/bold "verify") "                Run exercises in order; use --all to check every exercise\n"
        "  " (ui/bold "next") "                  Advance to the next pending exercise (if current is solved)\n"
        "  " (ui/bold "jump <name>") "           Set the current exercise by name or number\n"
        "  " (ui/bold "reset <name>") "          Restore an exercise to its initial template\n"
        "  " (ui/bold "reset-all") "             Reset all exercises, solution stubs, and progress\n"
        "  " (ui/bold "solution <name>") "       Print and reveal the reference solution for an exercise\n"
        "  " (ui/bold "init") "                  Initialize any missing exercise or solution stub files\n\n"
        (ui/bold "FLAGS:\n")
        "  --jvm                 Use JVM Clojure (`clj` for checks, `fast-repl` in `nvc`)\n"
        "  --bb                  Force Babashka (`bb`) nREPL (default)\n"
        "  --json                Output JSON (for `status`)\n"
        "  --no-color            Disable ANSI colors\n"
        "  -h, --help            Print this help message\n"
        "  -v, --version         Print version\n")))

(defn- parse-args
  [args]
  (loop [remaining args
         opts {:jvm? false
               :no-color? false
               :all? false
               :filter-mode nil}
         positional []]
    (if-let [a (first remaining)]
      (case a
        "--jvm" (recur (rest remaining) (assoc opts :jvm? true) positional)
        "--bb" (recur (rest remaining) (assoc opts :bb? true) positional)
        "--json" (recur (rest remaining) (assoc opts :json? true) positional)
        "--no-color" (recur (rest remaining) (assoc opts :no-color? true) positional)
        "--all" (recur (rest remaining) (assoc opts :all? true) positional)
        "--solved" (recur (rest remaining) (assoc opts :filter-mode :solved) positional)
        "--unsolved" (recur (rest remaining) (assoc opts :filter-mode :unsolved) positional)
        ("-h" "--help") (recur (rest remaining) (assoc opts :help? true) positional)
        ("-v" "--version") (recur (rest remaining) (assoc opts :version? true) positional)
        (recur (rest remaining) opts (conj positional a)))
      {:opts opts
       :cmd (first positional)
       :args (vec (rest positional))})))

(defn- resolve-target
  [exercises st arg]
  (let [q (or arg (:current st))
        ex (manifest/find-exercise exercises q)]
    (when-not ex
      (binding [*out* *err*]
        (println (ui/bold-red (str "Unknown exercise: " q)))
        (println "Run `./clojurelings list` to see available exercises.")))
    ex))

(defn- cmd-run!
  [root exercises opts arg]
  (solutions/init-workspace! root exercises)
  (let [st (state/read-state root exercises)]
    (if-let [ex (resolve-target exercises st arg)]
      (let [res (runner/run-exercise root ex opts)
            revealed? (atom false)]
        (when (:ok? res)
          (let [st' (state/mark-done st (:name ex))]
            (state/write-state! root st')
            (when (solutions/reveal-solution! root ex)
              (reset! revealed? true))))
        (print (ui/format-result res {:solution-revealed? @revealed?}))
        (flush)
        (if (:ok? res) 0 1))
      1)))

(defn- cmd-hint!
  [root exercises arg]
  (let [st (state/read-state root exercises)]
    (if-let [ex (resolve-target exercises st arg)]
      (do
        (println (ui/format-hint ex))
        0)
      1)))

(defn- cmd-list!
  [root exercises opts]
  (let [st (state/read-state root exercises)]
    (print (ui/format-list exercises st opts))
    (flush)
    0))

(defn- cmd-next!
  [root exercises]
  (let [st (state/read-state root exercises)
        cur (manifest/find-exercise exercises (:current st))]
    (if-not (contains? (:done st) (:name cur))
      (do
        (println (ui/yellow (str "Current exercise `" (:name cur) "` is not solved yet. Run `./clojurelings run` first.")))
        1)
      (if-let [nxt (state/next-pending exercises st)]
        (do
          (state/write-state! root (state/set-current st (:name nxt)))
          (println (str (ui/green "Moved to next exercise: ") (ui/bold (:path nxt))))
          0)
        (do
          (println (ui/format-completion (count exercises)))
          0)))))

(defn- cmd-verify!
  [root exercises opts]
  (solutions/init-workspace! root exercises)
  (let [st (state/read-state root exercises)]
    (if (:all? opts)
      (let [results (runner/run-all-parallel root exercises opts)
            passing (filter :ok? results)
            failing (remove :ok? results)
            done-set (set (map (comp :name :exercise) passing))]
        (doseq [{:keys [exercise]} passing]
          (solutions/reveal-solution! root exercise))
        (state/write-state! root
                            {:current (or (:name (:exercise (first failing)))
                                          (:current st))
                             :done done-set})
        (doseq [{:keys [ok? exercise elapsed-ms]} results]
          (println (format "%s %-20s %s %s"
                           (if ok? (ui/green "✓") (ui/red "✗"))
                           (:name exercise)
                           (ui/dim (:path exercise))
                           (ui/dim (str "(" elapsed-ms " ms)")))))
        (println)
        (println (ui/progress-bar (count passing) (count exercises)))
        (if (empty? failing)
          (do (println (ui/format-completion (count exercises))) 0)
          1))
      (loop [remaining exercises
             done-set (:done st)]
        (if-let [ex (first remaining)]
          (let [res (runner/run-exercise root ex opts)]
            (if (:ok? res)
              (do
                (println (str (ui/green "✓ ") (:path ex) (ui/dim (str " (" (:elapsed-ms res) " ms)"))))
                (solutions/reveal-solution! root ex)
                (recur (rest remaining) (conj done-set (:name ex))))
              (do
                (state/write-state! root {:current (:name ex) :done (disj done-set (:name ex))})
                (println)
                (print (ui/format-result res {}))
                (println (ui/progress-bar (count (disj done-set (:name ex))) (count exercises)))
                1)))
          (do
            (state/write-state! root {:current (:name (last exercises)) :done done-set})
            (println (ui/format-completion (count exercises)))
            0))))))

(defn- cmd-reset!
  [root exercises arg]
  (let [st (state/read-state root exercises)]
    (if-let [ex (resolve-target exercises st arg)]
      (do
        (solutions/reset-exercise! root ex)
        (state/write-state! root (state/mark-pending st (:name ex)))
        (println (str (ui/green "Reset ") (ui/bold (:path ex)) " to its initial state."))
        0)
      1)))

(defn- cmd-reset-all!
  [root exercises]
  (solutions/reset-all! root exercises)
  (println (ui/green (str "Reset all " (count exercises) " exercises, solution stubs, and progress state.")))
  0)

(defn- cmd-solution!
  [root exercises arg]
  (let [st (state/read-state root exercises)]
    (if-let [ex (resolve-target exercises st arg)]
      (if-let [sol (solutions/read-solution root ex)]
        (do
          (solutions/reveal-solution! root ex)
          (println (ui/bold-cyan (str "Reference solution for " (:name ex) " (" (:solution-path ex) "):")))
          (println)
          (print sol)
          (flush)
          0)
        (do
          (println (ui/red "No reference solution available."))
          1))
      1)))

(defn- cmd-status!
  [root exercises opts]
  (let [st (state/read-state root exercises)
        cur (or (manifest/find-exercise exercises (:current st))
                (first exercises))
        done (:done st)]
    (if (:json? opts)
      (println
       (json/generate-string
        {:current (:name cur)
         :path (:path cur)
         :solution_path (:solution-path cur)
         :done_count (count done)
         :total (count exercises)
         :exercises (mapv (fn [ex]
                            {:index (inc (:index ex))
                             :name (:name ex)
                             :topic (:topic ex)
                             :path (:path ex)
                             :solution_path (:solution-path ex)
                             :done (contains? done (:name ex))
                             :current (= (:name cur) (:name ex))})
                          exercises)}))
      (do
        (println (ui/progress-bar (count done) (count exercises)))
        (println (str (ui/dim "Current exercise: ") (ui/bold (:path cur))))))
    0))

(defn- cmd-jump!
  [root exercises arg]
  (let [st (state/read-state root exercises)]
    (if-let [ex (resolve-target exercises st arg)]
      (do
        (state/write-state! root (state/set-current st (:name ex)))
        (println (:path ex))
        0)
      1)))

(defn dispatch
  [root raw-args]
  (let [{:keys [opts cmd args]} (parse-args raw-args)]
    (binding [ui/*color?* (if (:no-color? opts) false ui/*color?*)]
      (cond
        (:help? opts) (do (print-help!) 0)
        (:version? opts) (do (println (str "clojurelings " version)) 0)
        :else
        (let [exercises (manifest/load-exercises root)]
          (case (or cmd "watch")
            "watch" (do (watch/start! root exercises opts) 0)
            "nvc" (nvc/launch! root exercises opts)
            "run" (cmd-run! root exercises opts (first args))
            "hint" (cmd-hint! root exercises (first args))
            "list" (cmd-list! root exercises opts)
            "status" (cmd-status! root exercises opts)
            "verify" (cmd-verify! root exercises opts)
            "check-all" (cmd-verify! root exercises (assoc opts :all? true))
            "next" (cmd-next! root exercises)
            "jump" (cmd-jump! root exercises (first args))
            "reset" (cmd-reset! root exercises (first args))
            "reset-all" (cmd-reset-all! root exercises)
            "solution" (cmd-solution! root exercises (first args))
            "init" (do (solutions/init-workspace! root exercises)
                       (println (ui/green "Workspace initialized."))
                       0)
            (do
              (binding [*out* *err*]
                (println (ui/bold-red (str "Unknown command: " cmd)))
                (println "Run `./clojurelings --help` for usage."))
              1)))))))

(defn -main
  [& args]
  (let [exit-code (dispatch "." args)]
    (when (and (number? exit-code) (not (zero? exit-code)))
      (System/exit exit-code))))

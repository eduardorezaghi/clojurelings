(ns clojurelings.ui
  (:require [clojure.string :as str]))

(def ^:dynamic *color?*
  (nil? (System/getenv "NO_COLOR")))

(defn- ansi
  [code s]
  (if *color?*
    (str "\u001b[" code "m" s "\u001b[0m")
    (str s)))

(defn bold [s] (ansi "1" s))
(defn dim [s] (ansi "2" s))
(defn red [s] (ansi "31" s))
(defn green [s] (ansi "32" s))
(defn yellow [s] (ansi "33" s))
(defn blue [s] (ansi "34" s))
(defn magenta [s] (ansi "35" s))
(defn cyan [s] (ansi "36" s))
(defn bold-green [s] (ansi "1;32" s))
(defn bold-red [s] (ansi "1;31" s))
(defn bold-yellow [s] (ansi "1;33" s))
(defn bold-cyan [s] (ansi "1;36" s))

(defn clear-screen!
  []
  (when *color?*
    (print "\u001b[2J\u001b[H")
    (flush)))

(defn progress-bar
  [done-count total-count]
  (let [width 30
        pct (if (pos? total-count)
              (int (Math/round (double (* 100.0 (/ done-count total-count)))))
              0)
        filled (if (pos? total-count)
                 (int (Math/round (double (* width (/ done-count total-count)))))
                 0)
        empty-cnt (- width filled)
        bar (str (green (apply str (repeat filled "█")))
                 (dim (apply str (repeat empty-cnt "░"))))]
    (str "Progress: [" bar "] " (bold (str done-count "/" total-count))
         " (" pct "%)")))

(defn format-result
  [{:keys [exercise ok? stdout test-output error timed-out? has-placeholder? elapsed-ms]}
   {:keys [solution-revealed?]}]
  (let [sb (StringBuilder.)]
    (when-not (str/blank? stdout)
      (.append sb (str (dim "─── Output ─────────────────────────────────────────\n")
                       (str/trim-newline stdout) "\n"
                       (dim "────────────────────────────────────────────────────\n\n"))))
    (if ok?
      (do
        (.append sb (str (bold-green "✓ Successfully ran ")
                         (bold (:path exercise))
                         (dim (str " (" elapsed-ms " ms)")) "\n"))
        (when-not (str/blank? test-output)
          (.append sb (str (dim (str/trim-newline test-output)) "\n")))
        (when solution-revealed?
          (.append sb (str "\n" (cyan "💡 Reference solution saved to: ")
                           (bold (:solution-path exercise)) "\n"))))
      (do
        (.append sb (str (bold-red "✗ Exercise failed: ")
                         (bold (:path exercise))
                         (dim (str " (" elapsed-ms " ms)")) "\n\n"))
        (when timed-out?
          (.append sb (str (bold-yellow "Timed out! Check for an infinite loop or unrealized recursion.\n\n"))))
        (when-not (str/blank? test-output)
          (.append sb (str (red (str/trim-newline test-output)) "\n\n")))
        (when-not (str/blank? error)
          (.append sb (str (red (str/trim-newline error)) "\n\n")))
        (when has-placeholder?
          (.append sb (str (yellow "Tip: Replace every `___` placeholder with valid Clojure code.\n"))))))
    (str sb)))

(defn format-hint
  [exercise]
  (str "\n"
       (bold-yellow (str "Hint for " (:name exercise) " (" (:path exercise) "):"))
       "\n"
       (:hint exercise)
       "\n"))

(defn format-list
  [exercises {:keys [current done]} {:keys [filter-mode]}]
  (let [filtered (case filter-mode
                   :solved (filter #(contains? done (:name %)) exercises)
                   :unsolved (remove #(contains? done (:name %)) exercises)
                   exercises)
        header (format "%-4s %-20s %-46s %-10s" "#" "Name" "Path" "Status")
        sep (apply str (repeat 84 "─"))
        rows (for [ex filtered
                   :let [is-done? (contains? done (:name ex))
                         is-cur? (= current (:name ex))
                         idx-str (str (inc (:index ex)))
                         status (cond
                                  (and is-cur? is-done?) (bold-green "▶ Done")
                                  is-cur? (bold-cyan "▶ Current")
                                  is-done? (green "✓ Done")
                                  :else (yellow "○ Pending"))
                         line (format "%-4s %-20s %-46s %s"
                                      idx-str
                                      (:name ex)
                                      (:path ex)
                                      status)]]
               (if is-cur? (bold line) line))]
    (str (bold header) "\n"
         (dim sep) "\n"
         (str/join "\n" rows) "\n\n"
         (progress-bar (count done) (count exercises)) "\n")))

(defn format-completion
  [total]
  (str "\n"
       (bold-green "🎉 Congratulations! You solved all " total " Clojurelings exercises! 🎉")
       "\n\n"
       (cyan "  (defn clojurian [] :enlightened)") "\n"
       (dim "  You can revisit any exercise with `clojurelings run <name>` or `clojurelings reset <name>`.")
       "\n"))

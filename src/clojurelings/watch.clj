(ns clojurelings.watch
  (:require [babashka.fs :as fs]
            [babashka.process :as p]
            [clojure.string :as str]
            [clojurelings.manifest :as manifest]
            [clojurelings.runner :as runner]
            [clojurelings.solutions :as solutions]
            [clojurelings.state :as state]
            [clojurelings.ui :as ui]))

(defn- tty?
  []
  (some? (System/console)))

(defn- stty!
  [& args]
  (try
    (let [res (p/shell {:in :inherit :out :string :err :string :continue true}
                       (apply str "stty " (str/join " " args)))]
      (when (zero? (:exit res))
        (str/trim (:out res))))
    (catch Exception _ nil)))

(defn- file-mtime
  [root exercise]
  (let [f (fs/file root (:path exercise))]
    (when (fs/exists? f)
      (.toMillis (fs/last-modified-time f)))))

(defn- render-watch-screen!
  [exercises st exercise result {:keys [show-hint? message solution-revealed?]}]
  (ui/clear-screen!)
  (println (ui/format-result result {:solution-revealed? solution-revealed?}))
  (when show-hint?
    (println (ui/format-hint exercise)))
  (when message
    (println (ui/cyan message)))
  (println (ui/progress-bar (count (:done st)) (count exercises)))
  (println (str (ui/dim "Current exercise: ") (ui/bold (:path exercise))))
  (println)
  (let [is-done? (contains? (:done st) (:name exercise))
        keys-line (if is-done?
                    (str (ui/bold-green "n") ":next  "
                         (ui/bold "h") ":hint  "
                         (ui/bold "l") ":list  "
                         (ui/bold "r") ":reset  "
                         (ui/bold "s") ":solution  "
                         (ui/bold "c") ":check-all  "
                         (ui/bold "q") ":quit")
                    (str (ui/bold "h") ":hint  "
                         (ui/bold "l") ":list  "
                         (ui/bold "r") ":reset  "
                         (ui/bold "c") ":check-all  "
                         (ui/bold "q") ":quit"))]
    (println keys-line)
    (when is-done?
      (println (ui/dim "Exercise solved! Press `n` to move to the next exercise, or keep editing to experiment.")))
    (flush)))

(defn- read-key-or-line
  [raw-mode?]
  (if raw-mode?
    (let [ch (.read System/in)]
      (cond
        (= ch -1) :eof
        (= ch 3) :quit ;; Ctrl-C
        :else (let [c (Character/toLowerCase (char ch))]
                (str c))))
    (let [line (read-line)]
      (if (nil? line)
        :eof
        (str/lower-case (str/trim line))))))

(defn- interactive-list!
  [exercises st raw-mode? saved-stty]
  (when (and raw-mode? saved-stty)
    (stty! saved-stty))
  (try
    (ui/clear-screen!)
    (println (ui/format-list exercises st {}))
    (print (ui/bold "Enter exercise # or name to jump (blank to return): "))
    (flush)
    (let [input (some-> (read-line) str/trim)]
      (when-not (str/blank? input)
        (manifest/find-exercise exercises input)))
    (finally
      (when raw-mode?
        (stty! "-icanon" "-echo" "min" "1" "time" "0")))))

(defn start!
  "Run Rustlings v6-style interactive watch mode."
  [root exercises opts]
  (solutions/init-workspace! root exercises)
  (let [st-atom (atom (state/read-state root exercises))
        running? (atom true)
        raw-mode? (tty?)
        saved-stty (when raw-mode? (stty! "-g"))
        restore-tty! (fn []
                       (when (and raw-mode? saved-stty)
                         (stty! saved-stty)))
        shutdown-hook (Thread. ^Runnable restore-tty!)
        current-ex #(or (manifest/find-exercise exercises (:current @st-atom))
                        (first exercises))
        ui-state (atom {:show-hint? false
                        :message nil
                        :solution-revealed? false
                        :result nil})
        evaluate-and-render!
        (fn [{:keys [message keep-hint?]}]
          (let [ex (current-ex)
                res (runner/run-exercise root ex opts)
                was-done? (contains? (:done @st-atom) (:name ex))
                revealed? (atom false)]
            (when (:ok? res)
              (when-not was-done?
                (swap! st-atom state/mark-done (:name ex))
                (state/write-state! root @st-atom)
                (when (solutions/reveal-solution! root ex)
                  (reset! revealed? true))))
            (swap! ui-state assoc
                   :result res
                   :show-hint? (if keep-hint? (:show-hint? @ui-state) false)
                   :message message
                   :solution-revealed? @revealed?)
            (render-watch-screen! exercises @st-atom ex res @ui-state)
            (when (and (:ok? res) (state/all-done? exercises @st-atom))
              (println (ui/format-completion (count exercises)))
              (flush))))
        last-mtime (atom (file-mtime root (current-ex)))
        watcher-thread
        (doto (Thread.
               ^Runnable
               (fn []
                 (while @running?
                   (Thread/sleep 150)
                   (when @running?
                     (let [ex (current-ex)
                           mt (file-mtime root ex)]
                       (when (and mt (not= mt @last-mtime))
                         (reset! last-mtime mt)
                         (evaluate-and-render! {})))))))
          (.setDaemon true))]
    (.addShutdownHook (Runtime/getRuntime) shutdown-hook)
    (try
      (when raw-mode?
        (stty! "-icanon" "-echo" "min" "1" "time" "0"))
      (evaluate-and-render! {})
      (.start watcher-thread)
      (loop []
        (when @running?
          (let [k (read-key-or-line raw-mode?)]
            (cond
              (or (= k :eof) (= k :quit) (= k "q"))
              (reset! running? false)

              (= k "h")
              (do
                (swap! ui-state update :show-hint? not)
                (render-watch-screen! exercises @st-atom (current-ex) (:result @ui-state) @ui-state)
                (recur))

              (= k "n")
              (let [ex (current-ex)]
                (if (contains? (:done @st-atom) (:name ex))
                  (if-let [nxt (state/next-pending exercises @st-atom)]
                    (do
                      (swap! st-atom state/set-current (:name nxt))
                      (state/write-state! root @st-atom)
                      (reset! last-mtime (file-mtime root nxt))
                      (evaluate-and-render! {}))
                    (do
                      (println (ui/format-completion (count exercises)))
                      (flush)))
                  (do
                    (swap! ui-state assoc :message "Solve the current exercise first (or press `l` to jump to another).")
                    (render-watch-screen! exercises @st-atom ex (:result @ui-state) @ui-state)))
                (recur))

              (= k "r")
              (let [ex (current-ex)]
                (solutions/reset-exercise! root ex)
                (swap! st-atom state/mark-pending (:name ex))
                (state/write-state! root @st-atom)
                (reset! last-mtime (file-mtime root ex))
                (evaluate-and-render! {:message (str "Reset " (:path ex) " to its initial state.")})
                (recur))

              (= k "s")
              (let [ex (current-ex)
                    sol-path (solutions/reveal-solution! root ex)]
                (swap! ui-state assoc :message
                       (if sol-path
                         (str "Reference solution written to: " sol-path)
                         "No reference solution found."))
                (render-watch-screen! exercises @st-atom ex (:result @ui-state) @ui-state)
                (recur))

              (= k "c")
              (do
                (println (ui/dim "\nChecking all exercises..."))
                (flush)
                (let [results (runner/run-all-parallel root exercises opts)
                      done-set (->> results (filter :ok?) (map (comp :name :exercise)) set)
                      first-fail (first (remove :ok? results))]
                  (doseq [{:keys [ok? exercise]} results
                          :when ok?]
                    (solutions/reveal-solution! root exercise))
                  (swap! st-atom assoc
                         :done done-set
                         :current (if first-fail
                                    (:name (:exercise first-fail))
                                    (:current @st-atom)))
                  (state/write-state! root @st-atom)
                  (reset! last-mtime (file-mtime root (current-ex)))
                  (evaluate-and-render!
                   {:message (str "Checked all " (count exercises) " exercises: "
                                  (count done-set) " passing, "
                                  (- (count exercises) (count done-set)) " pending.")}))
                (recur))

              (= k "l")
              (do
                (when-let [chosen (interactive-list! exercises @st-atom raw-mode? saved-stty)]
                  (swap! st-atom state/set-current (:name chosen))
                  (state/write-state! root @st-atom)
                  (reset! last-mtime (file-mtime root chosen)))
                (evaluate-and-render! {})
                (recur))

              (or (= k "\n") (= k "\r") (= k " "))
              (do
                (evaluate-and-render! {})
                (recur))

              :else
              (recur)))))
      (println (ui/dim "\nGoodbye! Your progress is saved in .clojurelings-state.txt."))
      (finally
        (reset! running? false)
        (restore-tty!)
        (try (.removeShutdownHook (Runtime/getRuntime) shutdown-hook)
             (catch Exception _ nil))))))

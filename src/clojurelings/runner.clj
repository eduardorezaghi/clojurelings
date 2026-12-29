(ns clojurelings.runner
  (:require [babashka.fs :as fs]
            [babashka.process :as p]
            [clojure.edn :as edn]
            [clojure.string :as str]))

(def ^:private result-marker "::CLOJURELINGS_RESULT:: ")

(defn- contains-placeholder?
  [src]
  (boolean (re-find #"(?m)(?:^|[\s(\[{])___(?:$|[\s)\]},])" src)))

(defn- build-eval-code
  [{:keys [file run-main? run-tests? min-assertions]}]
  (str
   "(require '[clojure.test :as t] '[clojure.string :as str])\n"
   "(let [cfg " (pr-str {:file file
                        :run-main? (boolean run-main?)
                        :run-tests? (boolean run-tests?)
                        :min-assertions (or min-assertions 1)}) "\n"
   "      stdout-sw (java.io.StringWriter.)\n"
   "      test-sw (java.io.StringWriter.)\n"
   "      result\n"
   "      (try\n"
   "        (let [src (slurp (:file cfg))\n"
   "              ns-match (re-find #\"\\(\\s*ns\\s+([a-zA-Z0-9._\\-\\*\\+!\\?]+)\" src)\n"
   "              ns-sym (when ns-match (symbol (second ns-match)))]\n"
   "          (binding [*out* stdout-sw]\n"
   "            (load-file (:file cfg))\n"
   "            (when (and (:run-main? cfg) ns-sym)\n"
   "              (when-let [m (ns-resolve ns-sym '-main)]\n"
   "                (m))))\n"
   "          (if (:run-tests? cfg)\n"
   "            (if-not ns-sym\n"
   "              {:ok? false :error \"Exercise file must declare a (ns ...) form.\"}\n"
   "              (let [summary (binding [*ns* (the-ns ns-sym)\n"
   "                                      t/*test-out* test-sw\n"
   "                                      *out* stdout-sw]\n"
   "                              (t/run-tests ns-sym))\n"
   "                    {:keys [test pass fail error]} summary\n"
   "                    min-a (:min-assertions cfg)]\n"
   "                (cond\n"
   "                  (pos? (+ (or fail 0) (or error 0)))\n"
   "                  {:ok? false :summary summary}\n"
   "                  (zero? (or test 0))\n"
   "                  {:ok? false :summary summary :error \"No deftest found in exercise namespace.\"}\n"
   "                  (< (or pass 0) min-a)\n"
   "                  {:ok? false :summary summary\n"
   "                   :error (str \"Expected at least \" min-a \" passing assertion(s), got \" (or pass 0) \".\")}\n"
   "                  :else\n"
   "                  {:ok? true :summary summary})))\n"
   "            {:ok? true}))\n"
   "        (catch Throwable e\n"
   "          {:ok? false\n"
   "           :error (str (or (.getMessage e) (str e))\n"
   "                       (when-let [d (ex-data e)]\n"
   "                         (when (or (:line d) (:column d))\n"
   "                           (str \" (line \" (:line d) \", col \" (:column d) \")\"))))}))]\n"
   "  (println \"::CLOJURELINGS_RESULT::\" (pr-str (assoc result :stdout (str stdout-sw) :test-output (str test-sw))))\n"
   "  (shutdown-agents))\n"))

(defn- parse-harness-output
  [raw-out raw-err]
  (let [lines (str/split-lines (or raw-out ""))
        marker-line (last (filter #(str/starts-with? % result-marker) lines))]
    (if marker-line
      (let [parsed (edn/read-string (subs marker-line (count result-marker)))]
        (if (and (not (:ok? parsed))
                 (str/blank? (:error parsed))
                 (str/blank? (:test-output parsed))
                 (not (str/blank? raw-err)))
          (assoc parsed :error raw-err)
          parsed))
      {:ok? false
       :stdout raw-out
       :error (if-not (str/blank? raw-err)
                raw-err
                "Process exited without returning a test result.")})))

(defn run-exercise
  "Execute a single exercise in an isolated subprocess (bb by default, or clj with :jvm? true)."
  ([root exercise] (run-exercise root exercise {}))
  ([root exercise {:keys [jvm? timeout-ms file-override]}]
   (let [t0 (System/currentTimeMillis)
         target-file (fs/file root (or file-override (:path exercise)))
         timeout (or timeout-ms (if jvm? 30000 10000))]
     (if-not (fs/exists? target-file)
       {:exercise exercise
        :ok? false
        :error (str "Exercise file not found: " target-file)
        :elapsed-ms (- (System/currentTimeMillis) t0)}
       (let [src (slurp target-file)
             has-placeholder? (contains-placeholder? src)
             code (build-eval-code {:file (str (fs/absolutize target-file))
                                    :run-main? (:run-main exercise)
                                    :run-tests? (:test exercise)
                                    :min-assertions (:min-assertions exercise)})
             cmd (if jvm?
                   ["clj" "-M" "-e" code]
                   ["bb" "-e" code])
             proc (p/process cmd {:dir (str root)
                                  :out :string
                                  :err :string})
             finished (deref proc timeout ::timeout)]
         (if (= finished ::timeout)
           (do
             (p/destroy-tree proc)
             {:exercise exercise
              :ok? false
              :timed-out? true
              :has-placeholder? has-placeholder?
              :error (str "Execution exceeded " timeout " ms.")
              :elapsed-ms (- (System/currentTimeMillis) t0)})
           (let [parsed (parse-harness-output (:out finished) (:err finished))]
             (assoc parsed
                    :exercise exercise
                    :timed-out? false
                    :has-placeholder? has-placeholder?
                    :elapsed-ms (- (System/currentTimeMillis) t0)))))))))

(defn run-all-parallel
  "Run a sequence of exercises concurrently with bounded parallelism."
  ([root exercises] (run-all-parallel root exercises {}))
  ([root exercises opts]
   (let [workers (min 8 (max 1 (.availableProcessors (Runtime/getRuntime))))
         batches (partition-all workers exercises)]
     (vec
      (mapcat (fn [batch]
                (let [futs (mapv #(future (run-exercise root % opts)) batch)]
                  (mapv deref futs)))
              batches)))))

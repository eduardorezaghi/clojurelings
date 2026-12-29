(ns clojurelings.nvc
  (:require [babashka.fs :as fs]
            [babashka.process :as p]
            [clojure.string :as str]
            [clojurelings.manifest :as manifest]
            [clojurelings.solutions :as solutions]
            [clojurelings.state :as state]
            [clojurelings.ui :as ui])
  (:import [java.net InetSocketAddress ServerSocket Socket]))

(defn free-port
  []
  (with-open [ss (ServerSocket. 0)]
    (.getLocalPort ss)))

(defn port-open?
  [host port]
  (try
    (with-open [s (Socket.)]
      (.connect s (InetSocketAddress. ^String host (int port)) 100)
      true)
    (catch Exception _ false)))

(defn wait-for-port
  [host port timeout-ms]
  (let [deadline (+ (System/currentTimeMillis) timeout-ms)]
    (loop []
      (cond
        (port-open? host port) true
        (> (System/currentTimeMillis) deadline) false
        :else (do (Thread/sleep 40) (recur))))))

(defn- resolve-nvc-cmd
  []
  (cond
    (fs/which "nvc") ["nvc"]
    (fs/which "nvim") ["nvim"]
    :else nil))

(defn fast-repl-ready?
  "Return true when `fast-repl` is on PATH and `.dev/stamp` has been built in `root`."
  [root]
  (and (some? (fs/which "fast-repl"))
       (fs/exists? (fs/file root ".dev" "stamp"))))

(defn start-nrepl!
  "Start a managed nREPL server and write `.nrepl-port`.
   Defaults to `bb nrepl-server` (~105 ms); pass `{:jvm? true}` to use `fast-repl`
   (~654 ms with `.dev/` caches). Returns a handle map for `stop-nrepl!`."
  [root {:keys [jvm? bb?]}]
  (let [port (free-port)
        has-fast-repl? (some? (fs/which "fast-repl"))
        use-fast-repl? (and jvm? (not bb?) has-fast-repl?)
        cmd (if use-fast-repl?
              ["fast-repl" "--port" (str port)]
              ["bb" "nrepl-server" (str "127.0.0.1:" port)])
        kind (if use-fast-repl? "fast-repl" "bb")
        t0 (System/currentTimeMillis)
        proc (p/process cmd {:dir (str root)
                             :out :string
                             :err :string})
        port-file (fs/file root ".nrepl-port")
        ready? (wait-for-port "127.0.0.1" port (if use-fast-repl? 30000 5000))]
    (if ready?
      (do
        (spit port-file (str port "\n"))
        {:proc proc
         :port port
         :kind kind
         :elapsed-ms (- (System/currentTimeMillis) t0)
         :port-file port-file})
      (do
        (p/destroy-tree proc)
        (throw (ex-info (str "Timed out starting " kind " nREPL on port " port)
                        {:port port :kind kind}))))))

(defn stop-nrepl!
  [{:keys [proc port port-file]}]
  (when proc
    (try (p/destroy-tree proc) (catch Exception _ nil)))
  (when (and port-file (fs/exists? port-file))
    (try
      (when (= (str/trim (slurp port-file)) (str port))
        (fs/delete port-file))
      (catch Exception _ nil))))

(defn launch!
  "Start a managed nREPL server and open `nvc` with the Clojurelings companion script."
  [root exercises opts]
  (let [editor-cmd (resolve-nvc-cmd)]
    (if-not editor-cmd
      (do
        (binding [*out* *err*]
          (println (ui/bold-red "Could not find `nvc` or `nvim` in PATH.")))
        1)
      (do
        (solutions/init-workspace! root exercises)
        (let [abs-root (str (fs/absolutize root))
              st (state/read-state abs-root exercises)
              cur (or (manifest/find-exercise exercises (:current st))
                      (first exercises))
              lua-script (str (fs/file abs-root "editor" "clojurelings.lua"))
              _ (println (ui/dim "Starting Clojurelings nREPL..."))
              nrepl (start-nrepl! abs-root opts)
              cleanup! #(stop-nrepl! nrepl)
              hook (Thread. ^Runnable cleanup!)
              env (cond-> (into {} (System/getenv))
                    true (assoc "CLOJURELINGS_ROOT" abs-root
                                "CLOJURELINGS_PORT" (str (:port nrepl))
                                "CLOJURELINGS_NREPL_KIND" (:kind nrepl))
                    (:jvm? opts) (assoc "CLOJURELINGS_JVM" "1")
                    (= editor-cmd ["nvim"]) (assoc "NVIM_APPNAME" "nvim-clj"))]
          (.addShutdownHook (Runtime/getRuntime) hook)
          (try
            (println (str (ui/green "✓ ") (:kind nrepl) " nREPL ready on port "
                          (ui/bold (:port nrepl))
                          (ui/dim (str " (" (:elapsed-ms nrepl) " ms)"))
                          " — launching nvc..."))
            (let [cmd (concat editor-cmd ["-S" lua-script (:path cur)])
                  res (apply p/shell {:dir abs-root
                                      :extra-env env
                                      :inherit true
                                      :continue true}
                             cmd)]
              (:exit res))
            (finally
              (cleanup!)
              (try (.removeShutdownHook (Runtime/getRuntime) hook)
                   (catch Exception _ nil)))))))))

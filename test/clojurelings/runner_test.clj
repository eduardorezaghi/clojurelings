(ns clojurelings.runner-test
  (:require [babashka.fs :as fs]
            [cheshire.core :as json]
            [clojure.string :as str]
            [clojure.test :refer [deftest is testing]]
            [clojurelings.cli :as cli]
            [clojurelings.manifest :as manifest]
            [clojurelings.nvc :as nvc]
            [clojurelings.runner :as runner]
            [clojurelings.solutions :as solutions]
            [clojurelings.state :as state]
            [clojurelings.ui :as ui]))

(def project-root ".")

(deftest manifest-coherence-test
  (let [exercises (manifest/load-exercises project-root)
        names (map :name exercises)]
    (is (= 60 (count exercises)))
    (is (= (count names) (count (set names))) "All exercise names must be unique")
    (doseq [ex exercises]
      (is (not (str/blank? (:hint ex))) (str "Missing hint for " (:name ex)))
      (is (fs/exists? (fs/file project-root (:template-exercise ex)))
          (str "Missing exercise template for " (:name ex)))
      (is (fs/exists? (fs/file project-root (:template-solution ex)))
          (str "Missing solution template for " (:name ex)))
      (is (fs/exists? (fs/file project-root (:path ex)))
          (str "Missing workspace exercise for " (:name ex)))
      (is (fs/exists? (fs/file project-root (:solution-path ex)))
          (str "Missing workspace solution stub for " (:name ex))))))

(deftest state-roundtrip-and-navigation-test
  (let [tmp (str (fs/create-temp-dir {:prefix "clojurelings-state-"}))
        exercises (manifest/load-exercises project-root)]
    (try
      (let [st0 (state/read-state tmp exercises)]
        (is (= "intro1" (:current st0)))
        (is (= #{} (:done st0)))
        (let [st1 (-> st0
                      (state/mark-done "intro1")
                      (state/set-current "intro2"))]
          (state/write-state! tmp st1)
          (is (= st1 (state/read-state tmp exercises)))
          (is (= "expressions1" (:name (state/next-pending exercises st1))))))
      (finally
        (fs/delete-tree tmp)))))

(deftest workspace-solve-reveal-and-reset-test
  (let [tmp (str (fs/create-temp-dir {:prefix "clojurelings-ws-"}))
        exercises (take 3 (manifest/load-exercises project-root))
        intro2 (second exercises)]
    (try
      (fs/copy (fs/file project-root "exercises.edn") (fs/file tmp "exercises.edn"))
      (fs/copy-tree (fs/file project-root "resources") (fs/file tmp "resources"))
      (solutions/init-workspace! tmp exercises)

      (testing "initial intro2 fails and solution is a stub"
        (let [res (runner/run-exercise tmp intro2)]
          (is (false? (:ok? res)))
          (is (str/includes? (slurp (fs/file tmp (:solution-path intro2)))
                             "DON'T EDIT THIS SOLUTION FILE"))))

      (testing "solving intro2 passes and reveals reference solution"
        (let [sol-src (solutions/read-solution tmp intro2)]
          (spit (fs/file tmp (:path intro2)) sol-src))
        (let [exit (with-out-str (cli/dispatch tmp ["--no-color" "run" "intro2"]))]
          (is (str/includes? exit "Successfully ran"))
          (is (str/includes? (slurp (fs/file tmp (:solution-path intro2)))
                             "(println \"Hello, Clojure!\")"))))

      (testing "reset restores initial broken exercise and stub solution"
        (with-out-str (cli/dispatch tmp ["--no-color" "reset" "intro2"]))
        (let [res (runner/run-exercise tmp intro2)]
          (is (false? (:ok? res)))
          (is (str/includes? (slurp (fs/file tmp (:solution-path intro2)))
                             "DON'T EDIT THIS SOLUTION FILE"))))
      (finally
        (fs/delete-tree tmp)))))

(deftest runner-timeout-test
  (let [tmp (str (fs/create-temp-dir {:prefix "clojurelings-timeout-"}))
        loop-file (fs/file tmp "infinite.clj")]
    (try
      (spit loop-file "(ns clojurelings.inf)\n(loop [] (recur))\n")
      (let [res (runner/run-exercise tmp
                                     {:name "inf" :path "infinite.clj" :test false :run-main false}
                                     {:timeout-ms 400})]
        (is (false? (:ok? res)))
        (is (true? (:timed-out? res))))
      (finally
        (fs/delete-tree tmp)))))

(deftest ui-progress-bar-test
  (binding [ui/*color?* false]
    (is (str/includes? (ui/progress-bar 0 60) "0/60 (0%)"))
    (is (str/includes? (ui/progress-bar 1 60) "1/60 (2%)"))
    (is (str/includes? (ui/progress-bar 30 60) "30/60 (50%)"))
    (is (str/includes? (ui/progress-bar 60 60) "60/60 (100%)"))))

(deftest status-json-and-jump-test
  (let [tmp (str (fs/create-temp-dir {:prefix "clojurelings-status-"}))]
    (try
      (fs/copy (fs/file project-root "exercises.edn") (fs/file tmp "exercises.edn"))
      (let [out (with-out-str (cli/dispatch tmp ["--no-color" "status" "--json"]))
            parsed (json/parse-string out true)]
        (is (= "intro1" (:current parsed)))
        (is (= 60 (:total parsed)))
        (is (= 0 (:done_count parsed)))
        (is (= 60 (count (:exercises parsed)))))
      (let [jump-out (str/trim (with-out-str (cli/dispatch tmp ["--no-color" "jump" "quiz1"])))
            out2 (with-out-str (cli/dispatch tmp ["--no-color" "status" "--json"]))
            parsed2 (json/parse-string out2 true)]
        (is (= "exercises/quizzes/quiz1.clj" jump-out))
        (is (= "quiz1" (:current parsed2))))
      (finally
        (fs/delete-tree tmp)))))

(deftest nrepl-lifecycle-test
  (let [tmp (str (fs/create-temp-dir {:prefix "clojurelings-nrepl-"}))]
    (try
      (let [handle (nvc/start-nrepl! tmp {:jvm? false})
            port-file (fs/file tmp ".nrepl-port")]
        (try
          (is (= "bb" (:kind handle)))
          (is (nvc/port-open? "127.0.0.1" (:port handle)))
          (is (fs/exists? port-file))
          (is (= (str (:port handle)) (str/trim (slurp port-file))))
          (finally
            (nvc/stop-nrepl! handle)))
        (is (not (fs/exists? port-file))))
      (finally
        (fs/delete-tree tmp))))
  (when (nvc/fast-repl-ready? project-root)
    (testing "bb is default in clojurelings, --jvm selects fast-repl"
      (let [bb-handle (nvc/start-nrepl! project-root {})]
        (try
          (is (= "bb" (:kind bb-handle)))
          (is (nvc/port-open? "127.0.0.1" (:port bb-handle)))
          (finally
            (nvc/stop-nrepl! bb-handle))))
      (let [jvm-handle (nvc/start-nrepl! project-root {:jvm? true})]
        (try
          (is (= "fast-repl" (:kind jvm-handle)))
          (is (nvc/port-open? "127.0.0.1" (:port jvm-handle)))
          (finally
            (nvc/stop-nrepl! jvm-handle)))))))

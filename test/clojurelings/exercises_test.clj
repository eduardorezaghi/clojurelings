(ns clojurelings.exercises-test
  (:require [clojure.test :refer [deftest is testing]]
            [clojurelings.manifest :as manifest]
            [clojurelings.runner :as runner]))

(def project-root ".")

(deftest initial-exercises-behavior-test
  (let [exercises (manifest/load-exercises project-root)
        results (runner/run-all-parallel
                 project-root
                 (mapv #(assoc % :path (:template-exercise %)) exercises))]
    (doseq [{:keys [exercise ok? error test-output]} results]
      (if (= "intro1" (:name exercise))
        (is (true? ok?)
            (str "intro1 should pass out of the box, got error: " error))
        (is (false? ok?)
            (str "Initial exercise " (:name exercise) " should FAIL before solving! "
                 "test-output=" test-output))))))

(deftest all-reference-solutions-pass-test
  (let [exercises (manifest/load-exercises project-root)
        results (runner/run-all-parallel
                 project-root
                 (mapv #(assoc % :path (:template-solution %)) exercises))]
    (doseq [{:keys [exercise ok? error test-output]} results]
      (testing (:name exercise)
        (is (true? ok?)
            (str "Reference solution FAILED for " (:name exercise)
                 "\nerror: " error
                 "\ntest-output:\n" test-output))))))

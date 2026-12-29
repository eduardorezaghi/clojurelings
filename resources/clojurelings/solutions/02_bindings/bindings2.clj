(ns clojurelings.bindings2
  (:require [clojure.test :refer [deftest is]]))

(defn compute [x]
  (let [original x
        x (* x 2)
        x (+ x 10)]
    [original x]))

(deftest sequential-let-test
  (is (= [5 20] (compute 5)))
  (is (= [0 10] (compute 0)))
  (is (= [-3 4] (compute -3))))

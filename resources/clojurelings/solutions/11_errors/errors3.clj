(ns clojurelings.errors3
  (:require [clojure.test :refer [deftest is]]))

(defn safe-div [a b]
  (if (zero? b)
    {:error :division-by-zero}
    {:ok (/ a b)}))

(defn positive-sqrt [x]
  {:pre [(not (neg? x))]}
  (Math/sqrt x))

(deftest data-errors-and-preconditions-test
  (is (= {:ok 5} (safe-div 10 2)))
  (is (= {:error :division-by-zero} (safe-div 10 0)))
  (is (= 4.0 (positive-sqrt 16)))
  (is (thrown? AssertionError (positive-sqrt -1))))

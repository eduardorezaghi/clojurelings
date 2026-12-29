(ns clojurelings.errors3
  (:require [clojure.test :refer [deftest is]]))

;; For expected domain errors, returning data maps `{:ok val}` / `{:error reason}`
;; keeps control flow pure and composable. For programming invariants, Clojure
;; supports `{:pre [...] :post [...]}` condition maps on `defn`.

;; TODO: Return `{:ok (/ a b)}` when `b` is non-zero, else `{:error :division-by-zero}`.
(defn safe-div [a b]
  ___)

;; TODO: Add a `:pre` condition to `positive-sqrt` asserting `(not (neg? x))`
;; (throws `AssertionError` when `x` is negative).
(defn positive-sqrt [x]
  (Math/sqrt x))

;; Don't change the tests below!
(deftest data-errors-and-preconditions-test
  (is (= {:ok 5} (safe-div 10 2)))
  (is (= {:error :division-by-zero} (safe-div 10 0)))
  (is (= 4.0 (positive-sqrt 16)))
  (is (thrown? AssertionError (positive-sqrt -1))))

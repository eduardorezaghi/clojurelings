(ns clojurelings.recursion3
  (:require [clojure.test :refer [deftest is]]))

;; `memoize` caches return values of pure functions.
;; `trampoline` enables stack-safe mutual recursion: instead of calling each other
;; directly, functions return zero-arg thunks `#(...)`.

;; TODO: Create a memoized version of `slow-double` so repeated calls with the
;; same input only invoke `calls` once.
(def calls (atom 0))

(def fast-double
  ___)

;; TODO: Implement stack-safe mutual recursion using `trampoline`:
;; `my-even?` and `my-odd?` should work even for `n = 50000`!
(declare my-odd-step)

(defn my-even-step [n]
  ___)

(defn my-odd-step [n]
  ___)

(defn my-even? [n]
  (trampoline my-even-step n))

(defn my-odd? [n]
  (trampoline my-odd-step n))

;; Don't change the tests below!
(deftest memoize-and-trampoline-test
  (reset! calls 0)
  (is (= 20 (fast-double 10)))
  (is (= 20 (fast-double 10)))
  (is (= 1 @calls))
  (is (true? (my-even? 50000)))
  (is (false? (my-odd? 50000)))
  (is (true? (my-odd? 50001))))

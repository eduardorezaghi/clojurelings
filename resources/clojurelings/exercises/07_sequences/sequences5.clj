(ns clojurelings.sequences5
  (:require [clojure.test :refer [deftest is]]))

;; Sequences in Clojure are LAZY: you can construct infinite streams with
;; `range`, `iterate`, `repeat`, and `cycle`, and consume only what you need!

;; TODO: Define an infinite lazy sequence of Fibonacci numbers starting with 0, 1, 1, 2, 3, 5...
;; Hint: `(map first (iterate (fn [[a b]] [b (+' a b)]) [0 1]))`.
(def fibs
  ___)

;; TODO: Using `for`, return all `[x y]` pairs where `x` and `y` are in `(range 1 6)`
;; and `(+ x y)` equals `target` and `(< x y)`.
(defn pairs-summing-to [target]
  ___)

;; Don't change the tests below!
(deftest lazy-sequences-test
  (is (= [0 1 1 2 3 5 8 13 21 34] (vec (take 10 fibs))))
  (is (= 6765 (nth fibs 20)))
  (is (= [[1 5] [2 4]] (vec (pairs-summing-to 6))))
  (is (= [[1 4] [2 3]] (vec (pairs-summing-to 5)))))

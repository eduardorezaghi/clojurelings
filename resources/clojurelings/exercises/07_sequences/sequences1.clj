(ns clojurelings.sequences1
  (:require [clojure.test :refer [deftest is]]))

;; `map` transforms every element of a sequence (lazily); `mapv` returns a vector.
;; Passing multiple collections to `map` walks them in lockstep!

;; TODO: Return a vector of squares of `nums` using `mapv`.
(defn squares [nums]
  ___)

;; TODO: Compute the dot product (sum of pairwise products) of two vectors `xs` and `ys`.
(defn dot-product [xs ys]
  ___)

;; Don't change the tests below!
(deftest map-test
  (is (= [1 4 9 16] (squares [1 2 3 4])))
  (is (vector? (squares [1 2])))
  (is (= 32 (dot-product [1 2 3] [4 5 6])))
  (is (= 0 (dot-product [] []))))

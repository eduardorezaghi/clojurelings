(ns clojurelings.transducers2
  (:require [clojure.test :refer [deftest is]]))

;; Built-in transducers include `cat` (flatten one level) and `dedupe` (drop
;; consecutive duplicates). You can also write your own transducer as a function
;; transforming a reducing function `rf` into a new 0/1/2-arity reducing function!

;; TODO: Compose a transducer using `cat` and `dedupe` to flatten a vector of
;; vectors and remove consecutive duplicates into a single vector.
(defn flatten-dedupe [nested]
  ___)

;; TODO: Write a custom transducer `(keep-positive)` that behaves like `(filter pos?)`
;; without calling `filter`!
(defn keep-positive []
  (fn [rf]
    (fn
      ([] (rf))
      ([result] (rf result))
      ([result input]
       ___))))

;; Don't change the tests below!
(deftest custom-transducers-test
  (is (= [1 2 3 2] (flatten-dedupe [[1 1 2] [2 3] [3 2]])))
  (is (= [1 4 7] (into [] (keep-positive) [-2 0 1 -5 4 7])))
  (is (= 12 (transduce (keep-positive) + 0 [-2 0 1 -5 4 7]))))

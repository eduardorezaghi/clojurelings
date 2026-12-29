(ns clojurelings.transducers1
  (:require [clojure.test :refer [deftest is]]))

;; Transducers are composable, collection-independent algorithmic transformations!
;; Calling `map`, `filter`, or `take` with 1 argument produces a transducer.
;; Unlike `->>`, transducers allocate ZERO intermediate sequences—and notice
;; that `(comp xf1 xf2)` applies `xf1` BEFORE `xf2`!

;; TODO: Compose a transducer `xf` that:
;; 1. Filters for `even?` numbers
;; 2. Squares each (`#(* % %)`)
;; 3. Takes the first 3 results
(def xf
  ___)

;; TODO: Apply `xf` to `coll` returning a vector using `into`.
(defn first-3-even-squares [coll]
  ___)

;; TODO: Apply `xf` to `coll` summing the results directly using `transduce`.
(defn sum-first-3-even-squares [coll]
  ___)

;; Don't change the tests below!
(deftest transducers-basics-test
  (is (= [4 16 36] (first-3-even-squares (range 1 20))))
  (is (= 56 (sum-first-3-even-squares (range 1 20))))
  (is (= 0 (sum-first-3-even-squares [1 3 5]))))

(ns clojurelings.bindings2
  (:require [clojure.test :refer [deftest is]]))

;; Bindings inside `let` are evaluated in order from top to bottom.
;; Later bindings can use earlier ones—and even shadow an earlier name
;; without mutating the outer value!

;; TODO: Complete the `let` bindings so `compute` starts with `x`, doubles it,
;; adds 10, and returns a vector `[original result]` where `original` is the
;; untouched input `x`.
(defn compute [x]
  (let [original x
        x ___
        x ___]
    [original x]))

;; Don't change the tests below!
(deftest sequential-let-test
  (is (= [5 20] (compute 5)))
  (is (= [0 10] (compute 0)))
  (is (= [-3 4] (compute -3))))

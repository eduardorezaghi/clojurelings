(ns clojurelings.bindings3
  (:require [clojure.test :refer [deftest is]]))

;; In Clojure, everything is an expression that returns a value.
;; `if` only takes ONE expression for the true branch and ONE for the false
;; branch. To run a side effect (like `println`) AND return a value, wrap
;; multiple expressions in `(do ...)`.

;; TODO: If `n` is positive, print "positive" and return `(* n 2)`.
;; Otherwise print "non-positive" and return 0.
(defn log-and-double [n]
  (if (pos? n)
    ___
    ___))

;; Don't change the tests below!
(deftest do-expression-test
  (let [out (atom nil)
        res (with-out-str (reset! out (log-and-double 4)))]
    (is (= "positive\n" res))
    (is (= 8 @out)))
  (let [out (atom nil)
        res (with-out-str (reset! out (log-and-double -2)))]
    (is (= "non-positive\n" res))
    (is (= 0 @out))))

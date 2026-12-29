(ns clojurelings.bindings1
  (:require [clojure.test :refer [deftest is]]))

;; Top-level values are bound with `def`.
;; Local, lexically-scoped values are bound with `(let [name val ...] body)`.

;; TODO: Define a top-level var `tax-rate` equal to 0.08.
(tax-rate 0.08)

;; TODO: Fix the `let` binding below so `subtotal` is `(* qty price)` and
;; the function returns `(+ subtotal (* subtotal tax-rate))`.
(defn total-with-tax [qty price]
  (let (subtotal (* qty price))
    (+ subtotal (* subtotal tax-rate))))

;; Don't change the tests below!
(deftest bindings-test
  (is (= 0.08 tax-rate))
  (is (= 108.0 (total-with-tax 2 50))))

(ns clojurelings.quiz1
  (:require [clojure.test :refer [deftest is]]))

;; Quiz 1 — Covers: Expressions, Bindings, Functions, Conditionals
;;
;; Part A: Bulk apple pricing (a classic from Rustlings!).
;; - An apple costs 2 clojbucks.
;; - If you buy MORE than 40 apples, every apple costs only 1 clojbuck!
;;
;; TODO: Write `(calculate-price-of-apples qty)`.
(defn calculate-price-of-apples [qty]
  ___)

;; Part B: Bank transfer fee calculator.
;; - If `tier` is `:vip`, fee is always 0.
;; - If `amount-cents` is <= 10000 ($100.00), fee is 0.
;; - Otherwise, fee is 2% of `amount-cents` (integer division via `quot`),
;;   capped at a maximum of 2500 cents ($25.00).
;;
;; TODO: Write `(transfer-fee amount-cents tier)` (1-arg defaults `tier` to `:standard`).
(defn transfer-fee
  ___)

;; Don't change the tests below!
(deftest quiz1-test
  (is (= 70 (calculate-price-of-apples 35)))
  (is (= 80 (calculate-price-of-apples 40)))
  (is (= 41 (calculate-price-of-apples 41)))
  (is (= 65 (calculate-price-of-apples 65)))

  (is (= 0 (transfer-fee 50000 :vip)))
  (is (= 0 (transfer-fee 10000)))
  (is (= 0 (transfer-fee 5000 :standard)))
  (is (= 400 (transfer-fee 20000)))
  (is (= 2500 (transfer-fee 500000 :standard))))

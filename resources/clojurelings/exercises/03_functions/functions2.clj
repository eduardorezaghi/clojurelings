(ns clojurelings.functions2
  (:require [clojure.test :refer [deftest is]]))

;; Clojure has no `return` keyword—the value of the last form in a function's
;; body is automatically returned.

;; TODO: Fix `square` and `discount-price` so both work properly.
(defn square [x]
  (return (* x x)))

(defn discount-price [price discount-pct]
  (let [factor (- 1 (/ discount-pct 100))]
    ___))

;; Don't change the tests below!
(deftest functions-return-test
  (is (= 25 (square 5)))
  (is (= 0 (square 0)))
  (is (= 80 (discount-price 100 20)))
  (is (= 150 (discount-price 200 25))))

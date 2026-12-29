(ns clojurelings.functions2
  (:require [clojure.test :refer [deftest is]]))

(defn square [x]
  (* x x))

(defn discount-price [price discount-pct]
  (let [factor (- 1 (/ discount-pct 100))]
    (* price factor)))

(deftest functions-return-test
  (is (= 25 (square 5)))
  (is (= 0 (square 0)))
  (is (= 80 (discount-price 100 20)))
  (is (= 150 (discount-price 200 25))))

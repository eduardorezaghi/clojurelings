(ns clojurelings.bindings1
  (:require [clojure.test :refer [deftest is]]))

(def tax-rate 0.08)

(defn total-with-tax [qty price]
  (let [subtotal (* qty price)]
    (+ subtotal (* subtotal tax-rate))))

(deftest bindings-test
  (is (= 0.08 tax-rate))
  (is (= 108.0 (total-with-tax 2 50))))

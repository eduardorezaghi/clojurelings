(ns clojurelings.expressions1
  (:require [clojure.test :refer [deftest is]]))

;; Clojure uses prefix notation: the operator always comes first inside
;; parentheses: `(+ 1 2 3)` instead of `1 + 2 + 3`.

;; TODO: Fix `sum-all` to add all four numbers using prefix notation.
(defn sum-all [a b c d]
  ___)

;; TODO: Convert Celsius to Fahrenheit: `(c * 9 / 5) + 32`.
(defn celsius->fahrenheit [c]
  ___)

;; Don't change the tests below!
(deftest arithmetic-test
  (is (= 10 (sum-all 1 2 3 4)))
  (is (= 32 (celsius->fahrenheit 0)))
  (is (= 212 (celsius->fahrenheit 100)))
  (is (= 68 (celsius->fahrenheit 20))))

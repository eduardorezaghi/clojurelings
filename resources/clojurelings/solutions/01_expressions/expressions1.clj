(ns clojurelings.expressions1
  (:require [clojure.test :refer [deftest is]]))

(defn sum-all [a b c d]
  (+ a b c d))

(defn celsius->fahrenheit [c]
  (+ (/ (* c 9) 5) 32))

(deftest arithmetic-test
  (is (= 10 (sum-all 1 2 3 4)))
  (is (= 32 (celsius->fahrenheit 0)))
  (is (= 212 (celsius->fahrenheit 100)))
  (is (= 68 (celsius->fahrenheit 20))))

(ns clojurelings.sequences2
  (:require [clojure.test :refer [deftest is]]))

;; Filtering and querying sequences:
;; - `filter` keeps elements where `(pred x)` is truthy; `remove` does the opposite.
;; - `keep` maps `f` and drops `nil` results (keeps `false`!).
;; - `some` returns the first truthy `(pred x)`; `every?` checks all elements.

;; TODO: Return a vector of positive even numbers from `nums`.
(defn positive-evens [nums]
  ___)

;; TODO: Return a vector of non-nil `:email` values from `users` using `keep`.
(defn valid-emails [users]
  ___)

;; TODO: Return true if every account has `(>= (:balance acc) 0)` and
;; at least one account is `:active`.
(defn healthy-bank? [accounts]
  ___)

;; Don't change the tests below!
(deftest filter-keep-some-test
  (is (= [2 4 6] (positive-evens [-4 -2 0 1 2 3 4 5 6])))
  (is (= ["a@x.com" "c@x.com"]
         (valid-emails [{:email "a@x.com"} {:name "no-email"} {:email "c@x.com"}])))
  (is (true? (healthy-bank? [{:balance 0 :active false} {:balance 50 :active true}])))
  (is (false? (healthy-bank? [{:balance -10 :active true}])))
  (is (false? (healthy-bank? [{:balance 50 :active false}]))))

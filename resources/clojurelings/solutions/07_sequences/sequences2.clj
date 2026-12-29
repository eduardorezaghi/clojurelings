(ns clojurelings.sequences2
  (:require [clojure.test :refer [deftest is]]))

(defn positive-evens [nums]
  (vec (filter #(and (pos? %) (even? %)) nums)))

(defn valid-emails [users]
  (vec (keep :email users)))

(defn healthy-bank? [accounts]
  (boolean (and (every? #(>= (:balance %) 0) accounts)
                (some :active accounts))))

(deftest filter-keep-some-test
  (is (= [2 4 6] (positive-evens [-4 -2 0 1 2 3 4 5 6])))
  (is (= ["a@x.com" "c@x.com"]
         (valid-emails [{:email "a@x.com"} {:name "no-email"} {:email "c@x.com"}])))
  (is (true? (healthy-bank? [{:balance 0 :active false} {:balance 50 :active true}])))
  (is (false? (healthy-bank? [{:balance -10 :active true}])))
  (is (false? (healthy-bank? [{:balance 50 :active false}]))))

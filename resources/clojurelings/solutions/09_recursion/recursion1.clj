(ns clojurelings.recursion1
  (:require [clojure.test :refer [deftest is]]))

(defn sum-up-to [n]
  (loop [acc 0
         i n]
    (if (<= i 0)
      acc
      (recur (+ acc i) (dec i)))))

(defn factorial [n]
  (loop [acc 1N
         i n]
    (if (<= i 1)
      acc
      (recur (*' acc i) (dec i)))))

(deftest loop-recur-test
  (is (= 0 (sum-up-to 0)))
  (is (= 55 (sum-up-to 10)))
  (is (= 5000050000 (sum-up-to 100000)))
  (is (= 1 (factorial 0)))
  (is (= 120 (factorial 5)))
  (is (= 2432902008176640000N (factorial 20))))

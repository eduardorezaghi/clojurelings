(ns clojurelings.sequences5
  (:require [clojure.test :refer [deftest is]]))

(def fibs
  (map first (iterate (fn [[a b]] [b (+' a b)]) [0 1])))

(defn pairs-summing-to [target]
  (for [x (range 1 6)
        y (range 1 6)
        :when (and (< x y) (= (+ x y) target))]
    [x y]))

(deftest lazy-sequences-test
  (is (= [0 1 1 2 3 5 8 13 21 34] (vec (take 10 fibs))))
  (is (= 6765 (nth fibs 20)))
  (is (= [[1 5] [2 4]] (vec (pairs-summing-to 6))))
  (is (= [[1 4] [2 3]] (vec (pairs-summing-to 5)))))

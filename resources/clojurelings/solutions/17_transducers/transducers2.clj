(ns clojurelings.transducers2
  (:require [clojure.test :refer [deftest is]]))

(defn flatten-dedupe [nested]
  (into [] (comp cat (dedupe)) nested))

(defn keep-positive []
  (fn [rf]
    (fn
      ([] (rf))
      ([result] (rf result))
      ([result input]
       (if (pos? input)
         (rf result input)
         result)))))

(deftest custom-transducers-test
  (is (= [1 2 3 2] (flatten-dedupe [[1 1 2] [2 3] [3 2]])))
  (is (= [1 4 7] (into [] (keep-positive) [-2 0 1 -5 4 7])))
  (is (= 12 (transduce (keep-positive) + 0 [-2 0 1 -5 4 7]))))

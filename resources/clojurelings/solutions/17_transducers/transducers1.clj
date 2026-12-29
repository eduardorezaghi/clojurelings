(ns clojurelings.transducers1
  (:require [clojure.test :refer [deftest is]]))

(def xf
  (comp (filter even?)
        (map #(* % %))
        (take 3)))

(defn first-3-even-squares [coll]
  (into [] xf coll))

(defn sum-first-3-even-squares [coll]
  (transduce xf + 0 coll))

(deftest transducers-basics-test
  (is (= [4 16 36] (first-3-even-squares (range 1 20))))
  (is (= 56 (sum-first-3-even-squares (range 1 20))))
  (is (= 0 (sum-first-3-even-squares [1 3 5]))))

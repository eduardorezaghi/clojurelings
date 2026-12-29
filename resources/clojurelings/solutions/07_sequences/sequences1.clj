(ns clojurelings.sequences1
  (:require [clojure.test :refer [deftest is]]))

(defn squares [nums]
  (mapv #(* % %) nums))

(defn dot-product [xs ys]
  (reduce + 0 (map * xs ys)))

(deftest map-test
  (is (= [1 4 9 16] (squares [1 2 3 4])))
  (is (vector? (squares [1 2])))
  (is (= 32 (dot-product [1 2 3] [4 5 6])))
  (is (= 0 (dot-product [] []))))
